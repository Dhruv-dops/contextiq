package com.contextiq.knowledge;

import com.contextiq.knowledge.dto.KnowledgeSearchResult;
import com.contextiq.knowledge.dto.SearchRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/knowledge")
public class KnowledgeIndexController {


    private final EmbeddingService embeddingService;
    private final KnowledgeSearchService searchService;

    public KnowledgeIndexController(EmbeddingService embeddingService,
                                    KnowledgeSearchService searchService) {
        this.embeddingService = embeddingService;
        this.searchService = searchService;
    }

    @PostMapping("/reindex")
    public Map<String, Integer> reindex() {
        return Map.of("indexed", embeddingService.indexAllMissing());
    }

    @PostMapping("/search")
    public List<KnowledgeSearchResult> search(@Valid @RequestBody SearchRequest request) {
        int limit = request.limit() == null ? 3 : Math.max(1, Math.min(request.limit(), 10));
        return searchService.search(request.query(), limit);
    }
}