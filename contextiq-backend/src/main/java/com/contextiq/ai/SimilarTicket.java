package com.contextiq.ai;

import java.util.List;

public record SimilarTicket(
        Long id,
        String subject,
        String status,
        double score,
        List<String> replies
) {}