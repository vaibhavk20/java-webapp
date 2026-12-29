package com.vfk.javawebapp.services.qa;

import com.vfk.javawebapp.dto.AnswerResponse;
import com.vfk.javawebapp.dto.ChunkMatchResponse;
import com.vfk.javawebapp.dto.SourceCitation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionAnswerService {

    private static final int TOP_K = 4;
    private static final double MIN_SIMILARITY = 0.50;
    private static final String NOT_FOUND_ANSWER =
            "I could not find enough information in your documents to answer that.";

    private final SearchService searchService;
    private final ChatService chatService;

    public QuestionAnswerService(SearchService searchService, ChatService chatService) {
        this.searchService = searchService;
        this.chatService = chatService;
    }

    public AnswerResponse ask(String userEmail, String question) {
        List<ChunkMatchResponse> relevant = searchService.search(userEmail, question, TOP_K)
                .stream()
                .filter(hit -> hit.similarity() >= MIN_SIMILARITY)
                .toList();

        if (relevant.isEmpty()) {
            return new AnswerResponse(NOT_FOUND_ANSWER, List.of());
        }

        String answer = chatService.answerFromContext(question, relevant);

        if (answer.startsWith("I could not find enough information")) {
            return new AnswerResponse(answer, List.of());
        }

        List<SourceCitation> sources = relevant.stream()
                .map(hit -> new SourceCitation(
                        hit.documentId(),
                        hit.fileName(),
                        hit.position(),
                        hit.similarity()))
                .toList();

        return new AnswerResponse(answer, sources);
    }
}
