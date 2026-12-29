package com.vfk.javawebapp.services.qa;

import com.vfk.javawebapp.dto.ChunkMatchResponse;
import com.vfk.javawebapp.entities.User;
import com.vfk.javawebapp.repositories.DocumentChunkRepository;
import com.vfk.javawebapp.repositories.UserRepository;
import com.vfk.javawebapp.services.ingestion.EmbeddingService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SearchService {

    private final DocumentChunkRepository chunkRepository;
    private final UserRepository userRepository;
    private final EmbeddingService embeddingService;

    public SearchService(DocumentChunkRepository chunkRepository,
                         UserRepository userRepository,
                         EmbeddingService embeddingService) {
        this.chunkRepository = chunkRepository;
        this.userRepository = userRepository;
        this.embeddingService = embeddingService;
    }

    public List<ChunkMatchResponse> search(String userEmail, String question, int topK) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        float[] queryVec = embeddingService.embed("search_query: " + question);
        String vectorLiteral = embeddingService.toPgVectorLiteral(queryVec);

        return chunkRepository.findTopRelevantChunks(owner.getId(), vectorLiteral, topK)
                .stream()
                .map(hit -> new ChunkMatchResponse(
                        hit.getDocumentId(),
                        hit.getFileName(),
                        hit.getPosition(),
                        hit.getSimilarity(),
                        hit.getContent()))
                .toList();
    }
}
