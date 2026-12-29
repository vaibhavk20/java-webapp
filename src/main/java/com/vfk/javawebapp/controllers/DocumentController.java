package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.DocumentResponse;
import com.vfk.javawebapp.services.documents.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED) // 202 Accepted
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
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 No Content
    public void delete(@AuthenticationPrincipal Jwt jwt,
                       @PathVariable Long id) {
        documentService.deleteDocument(jwt.getSubject(), id);
    }
}
