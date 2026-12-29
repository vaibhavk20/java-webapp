package com.vfk.javawebapp.services.ingestion;

import com.vfk.javawebapp.entities.Document;
import com.vfk.javawebapp.entities.DocumentChunk;
import com.vfk.javawebapp.entities.DocumentStatus;
import com.vfk.javawebapp.repositories.DocumentChunkRepository;
import com.vfk.javawebapp.repositories.DocumentRepository;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);
    private static final int MAX_CHARS = 2_000_000;

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final Tika tika = new Tika();

    public IngestionService(DocumentRepository documentRepository,
                            DocumentChunkRepository chunkRepository,
                            TextChunker textChunker,
                            EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.tika.setMaxStringLength(MAX_CHARS);
    }

    @Transactional
    public void processDocument(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));

        doc.setStatus(DocumentStatus.PROCESSING);
        documentRepository.saveAndFlush(doc);

        try {
            Path filePath = Paths.get(doc.getStoragePath());
            String extractedText = tika.parseToString(filePath);

            if (extractedText.length() >= MAX_CHARS) {
                throw new IllegalStateException("Document is too large to process");
            }

            List<String> pieces = textChunker.split(extractedText);
            if (pieces.isEmpty()) {
                throw new IllegalStateException("No extractable text found (possibly a scanned PDF)");
            }

            // 1. Embed all chunks upfront so partial Ollama failures never write incomplete chunks
            List<float[]> vectors = pieces.stream()
                    .map(p -> embeddingService.embed("search_document: " + p))
                    .toList();

            // 2. Replace old chunks atomically once all embeddings succeed
            chunkRepository.deleteAllByDocumentId(doc.getId());

            Long ownerId = doc.getOwner().getId();
            for (int i = 0; i < pieces.size(); i++) {
                DocumentChunk saved = chunkRepository.saveAndFlush(
                        new DocumentChunk(doc, ownerId, i, pieces.get(i)));
                chunkRepository.updateEmbedding(saved.getId(),
                        embeddingService.toPgVectorLiteral(vectors.get(i)));
            }

            doc.setStatus(DocumentStatus.READY);
            documentRepository.save(doc);
            log.info("Document {} processed and embedded into {} chunks", doc.getId(), pieces.size());

        } catch (Exception e) {
            log.error("Failed to process document {}: {}", doc.getId(), e.getMessage());
            doc.setStatus(DocumentStatus.FAILED);
            documentRepository.save(doc);
        }
    }
}
