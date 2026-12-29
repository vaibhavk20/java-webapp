package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.AnswerResponse;
import com.vfk.javawebapp.dto.ChunkMatchResponse;
import com.vfk.javawebapp.dto.QuestionRequest;
import com.vfk.javawebapp.services.qa.QuestionAnswerService;
import com.vfk.javawebapp.services.qa.SearchService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/questions")
public class QuestionController {

    private final SearchService searchService;
    private final QuestionAnswerService qaService;

    public QuestionController(SearchService searchService, QuestionAnswerService qaService) {
        this.searchService = searchService;
        this.qaService = qaService;
    }

    @PostMapping
    public AnswerResponse ask(@AuthenticationPrincipal Jwt jwt,
                              @Valid @RequestBody QuestionRequest request) {
        return qaService.ask(jwt.getSubject(), request.question());
    }

    @PostMapping("/search")
    public List<ChunkMatchResponse> searchChunks(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody QuestionRequest request) {
        return searchService.search(jwt.getSubject(), request.question(), 3);
    }
}
