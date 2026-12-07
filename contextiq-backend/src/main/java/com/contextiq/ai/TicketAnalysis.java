package com.contextiq.ai;

import java.util.List;

public record TicketAnalysis(
        String category,
        String summary,
        String sentiment,
        boolean urgent,
        String language,
        List<String> tags,
        String priority
) {}
