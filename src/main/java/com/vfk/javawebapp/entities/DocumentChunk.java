package com.vfk.javawebapp.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "chunks", indexes = {
        @Index(name = "idx_chunks_document_id", columnList = "document_id"),
        @Index(name = "idx_chunks_owner_id", columnList = "owner_id")
})
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    protected DocumentChunk() {
    }

    public DocumentChunk(Document document, Long ownerId, int position, String content) {
        this.document = document;
        this.ownerId = ownerId;
        this.position = position;
        this.content = content;
    }

    public Long getId() { return id; }
    public Document getDocument() { return document; }
    public Long getOwnerId() { return ownerId; }
    public int getPosition() { return position; }
    public String getContent() { return content; }
}
