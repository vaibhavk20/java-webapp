package com.vfk.javawebapp.dto;

import com.vfk.javawebapp.entities.Document;
import com.vfk.javawebapp.entities.DocumentStatus;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        String fileName,
        DocumentStatus status,
        Instant createdAt
) {
    public static DocumentResponse from(Document doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getFileName(),
                doc.getStatus(),
                doc.getCreatedAt()
        );
    }
}
