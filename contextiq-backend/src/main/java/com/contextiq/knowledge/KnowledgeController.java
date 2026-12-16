package com.contextiq.knowledge;

import com.contextiq.audit.AuditService;
import com.contextiq.knowledge.dto.KnowledgeChunkResponse;
import com.contextiq.knowledge.dto.KnowledgeDocumentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;
    private final AuditService audit;

    public KnowledgeController(KnowledgeService knowledgeService, AuditService audit) {
        this.knowledgeService = knowledgeService;
        this.audit = audit;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgeDocumentResponse upload(@RequestParam("file") MultipartFile file,
                                            @RequestParam(value = "title", required = false) String title,
                                            Principal principal) {
        KnowledgeDocumentResponse response = knowledgeService.upload(principal.getName(), title, file);
        audit.log(principal.getName(), "KNOWLEDGE_UPLOADED", "KNOWLEDGE", null,
                file.getOriginalFilename());
        return response;
    }

    @GetMapping
    public List<KnowledgeDocumentResponse> list() {
        return knowledgeService.list();
    }

    @GetMapping("/{id}/chunks")
    public List<KnowledgeChunkResponse> chunks(@PathVariable Long id) {
        return knowledgeService.chunks(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        knowledgeService.delete(id);
        audit.log(principal.getName(), "KNOWLEDGE_DELETED", "KNOWLEDGE", String.valueOf(id), null);
    }
}