package com.contextiq.ai;

import java.util.List;

public record SuggestedReply(
        boolean answerable,
        String reply,
        String confidence,
        double topScore,
        String note,
        List<Citation> citations,
        List<SimilarTicket> similarTickets
) {

    public record Citation(
            Long documentId,
            String documentTitle,
            int chunkIndex,
            double score,
            String content
    ) {}

}