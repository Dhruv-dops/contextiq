package com.contextiq.knowledge;

import com.contextiq.knowledge.dto.KnowledgeChunkResponse;
import com.contextiq.knowledge.dto.KnowledgeDocumentResponse;
import com.contextiq.knowledge.dto.KnowledgeUploadedEvent;
import com.contextiq.user.UserEntity;
import com.contextiq.user.UserRepo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final DocumentTextExtractor extractor;
    private final UserRepo userRepo;
    private final ApplicationEventPublisher eventPublisher;

    public KnowledgeService(KnowledgeDocumentRepository documentRepository,
                            KnowledgeChunkRepository chunkRepository,
                            DocumentTextExtractor extractor,
                            UserRepo userRepo,
                            ApplicationEventPublisher eventPublisher) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.extractor = extractor;
        this.userRepo = userRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public KnowledgeDocumentResponse upload(String email, String title, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a file.");
        }
        UserEntity admin = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        String text = extractor.extract(file);
        if (text.length() < 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No readable text found in this file.");
        }
        List<String> pieces = TextChunker.split(text);

        String fileName = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        String finalTitle = (title == null || title.isBlank()) ? fileName : title.trim();
        if (finalTitle.length() > 200) {
            finalTitle = finalTitle.substring(0, 200);
        }

        KnowledgeDocumentEntity doc = new KnowledgeDocumentEntity();
        doc.setTitle(finalTitle);
        doc.setFileName(fileName.length() > 255 ? fileName.substring(0, 255) : fileName);
        doc.setContentType(file.getContentType());
        doc.setCharCount(text.length());
        doc.setChunkCount(pieces.size());
        doc.setUploadedBy(admin);
        doc = documentRepository.save(doc);

        List<KnowledgeChunkEntity> chunks = new ArrayList<>();
        for (int i = 0; i < pieces.size(); i++) {
            chunks.add(new KnowledgeChunkEntity(doc.getId(), i, pieces.get(i)));
        }
        chunkRepository.saveAll(chunks);

        // After the commit, the listener embeds the new chunks in the background.
        eventPublisher.publishEvent(new KnowledgeUploadedEvent(doc.getId()));

        return KnowledgeDocumentResponse.from(doc);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeDocumentResponse> list() {
        return documentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(KnowledgeDocumentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KnowledgeChunkResponse> chunks(Long documentId) {
        if (!documentRepository.existsById(documentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found.");
        }
        return chunkRepository.findByDocumentIdOrderByChunkIndex(documentId)
                .stream()
                .map(KnowledgeChunkResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long documentId) {
        if (!documentRepository.existsById(documentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found.");
        }
        documentRepository.deleteById(documentId); // chunks are deleted by the database (CASCADE)
    }
}