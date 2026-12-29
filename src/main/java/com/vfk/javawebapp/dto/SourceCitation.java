package com.vfk.javawebapp.dto;

public record SourceCitation(
        Long documentId,
        String fileName,
        int position,
        double similarity
) {
}
