package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.ChunkMatchResponse;
import com.vfk.javawebapp.dto.QuestionRequest;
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

    public QuestionController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public List<ChunkMatchResponse> searchChunks(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody QuestionRequest request) {
        return searchService.search(jwt.getSubject(), request.question(), 3);
    }
}
