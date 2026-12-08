package com.contextiq.knowledge;

import java.util.ArrayList;
import java.util.List;

public class TextChunker {

    private static final int CHUNK_SIZE = 1000;
    private static final int OVERLAP = 150;

    private TextChunker() {}

    public static List<String> split(String text) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        int len = text.length();

        while (start < len) {
            int end = Math.min(start + CHUNK_SIZE, len);
            if (end < len) {
                end = findBreak(text, start, end);
            }
            String piece = text.substring(start, end).trim();
            if (!piece.isEmpty()) {
                chunks.add(piece);
            }
            if (end >= len) break;
            start = Math.max(end - OVERLAP, start + 1);
        }
        return chunks;
    }

    // prefer to cut at a paragraph, then a sentence, then a space
    private static int findBreak(String text, int start, int end) {
        int minPos = start + CHUNK_SIZE / 2;
        int p = text.lastIndexOf("\n\n", end);
        if (p >= minPos) return p;
        p = text.lastIndexOf(". ", end);
        if (p >= minPos) return p + 1;
        p = text.lastIndexOf(' ', end);
        if (p >= minPos) return p;
        return end;
    }

}
