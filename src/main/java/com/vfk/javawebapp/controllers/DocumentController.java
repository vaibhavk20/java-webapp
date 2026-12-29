package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.AnswerResponse;
import com.vfk.javawebapp.dto.DocumentResponse;
import com.vfk.javawebapp.dto.QuestionRequest;
import com.vfk.javawebapp.services.documents.DocumentService;
import com.vfk.javawebapp.services.qa.QuestionAnswerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final QuestionAnswerService qaService;

    public DocumentController(DocumentService documentService, QuestionAnswerService qaService) {
        this.documentService = documentService;
        this.qaService = qaService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DocumentResponse upload(@AuthenticationPrincipal Jwt jwt,
                                   @RequestParam("file") MultipartFile file) {
        return documentService.upload(jwt.getSubject(), file);
    }

    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return documentService.listMyDocuments(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public DocumentResponse getOne(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable Long id) {
        return documentService.getDocument(jwt.getSubject(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt,
                       @PathVariable Long id) {
        documentService.deleteDocument(jwt.getSubject(), id);
    }

    @PostMapping("/ask")
    public AnswerResponse ask(@AuthenticationPrincipal Jwt jwt,
                              @Valid @RequestBody QuestionRequest request) {
        return qaService.ask(jwt.getSubject(), request.question());
    }
}
