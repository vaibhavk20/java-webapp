package com.vfk.javawebapp.repositories;

import com.vfk.javawebapp.entities.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findAllByDocumentIdAndOwnerIdOrderByPositionAsc(Long documentId, Long ownerId);

    @Modifying
    @Query("delete from DocumentChunk c where c.document.id = :documentId")
    void deleteAllByDocumentId(@Param("documentId") Long documentId);

    @Modifying
    @Query(value = "UPDATE chunks SET embedding = CAST(:vectorLiteral AS vector) WHERE id = :chunkId",
            nativeQuery = true)
    void updateEmbedding(@Param("chunkId") Long chunkId,
                         @Param("vectorLiteral") String vectorLiteral);

    @Query(value = """
            SELECT c.id AS chunkId,
                   c.document_id AS documentId,
                   d.file_name AS fileName,
                   c.position AS position,
                   c.content AS content,
                   1 - (c.embedding <=> CAST(:queryVector AS vector)) AS similarity
            FROM chunks c
            JOIN documents d ON d.id = c.document_id
            WHERE c.owner_id = :ownerId
              AND d.status = 'READY'
              AND c.embedding IS NOT NULL
            ORDER BY c.embedding <=> CAST(:queryVector AS vector)
            LIMIT :topK
            """, nativeQuery = true)
    List<ChunkSearchHit> findTopRelevantChunks(@Param("ownerId") Long ownerId,
                                               @Param("queryVector") String queryVector,
                                               @Param("topK") int topK);

    interface ChunkSearchHit {
        Long getChunkId();
        Long getDocumentId();
        String getFileName();
        Integer getPosition();
        String getContent();
        Double getSimilarity();
    }
}
