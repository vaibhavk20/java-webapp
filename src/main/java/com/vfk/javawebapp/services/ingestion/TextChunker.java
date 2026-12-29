package com.vfk.javawebapp.services.ingestion;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {

    private static final int CHUNK_SIZE = 800;
    private static final int OVERLAP = 150;

    public List<String> split(String rawText) {
        if (rawText == null) {
            return List.of();
        }
        // Normalize excessive whitespace/newlines while keeping paragraph breaks
        String cleaned = rawText.replaceAll("\\r\\n?", "\n")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        if (cleaned.isEmpty()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        int start = 0;
        int length = cleaned.length();

        while (start < length) {
            int end = Math.min(start + CHUNK_SIZE, length);

            // Try to break cleanly at a space or newline instead of mid-word
            if (end < length) {
                int lastSpace = Math.max(cleaned.lastIndexOf(' ', end), cleaned.lastIndexOf('\n', end));
                if (lastSpace > start + (CHUNK_SIZE / 2)) {
                    end = lastSpace;
                }
            }

            String piece = cleaned.substring(start, end).trim();
            if (!piece.isEmpty()) {
                chunks.add(piece);
            }

            if (end >= length) {
                break;
            }
            start = Math.max(end - OVERLAP, start + 1);
        }

        return chunks;
    }
}
