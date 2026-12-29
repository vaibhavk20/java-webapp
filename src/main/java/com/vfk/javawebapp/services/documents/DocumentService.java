package com.vfk.javawebapp.services.documents;

import com.vfk.javawebapp.dto.DocumentResponse;
import com.vfk.javawebapp.entities.Document;
import com.vfk.javawebapp.entities.User;
import com.vfk.javawebapp.repositories.DocumentChunkRepository;
import com.vfk.javawebapp.repositories.DocumentRepository;
import com.vfk.javawebapp.repositories.UserRepository;
import com.vfk.javawebapp.services.ingestion.IngestionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private static final long MAX_BYTES = 10L * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of("application/pdf", "text/plain");

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final UserRepository userRepository;
    private final IngestionService ingestionService;
    private final Path storageRoot;

    public DocumentService(DocumentRepository documentRepository,
                           DocumentChunkRepository chunkRepository,
                           UserRepository userRepository,
                           IngestionService ingestionService,
                           @Value("${app.storage.dir:uploads}") String storageDir) throws IOException {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.userRepository = userRepository;
        this.ingestionService = ingestionService;
        this.storageRoot = Paths.get(storageDir).toAbsolutePath().normalize();
        Files.createDirectories(this.storageRoot);
    }

    @Transactional
    public DocumentResponse upload(String userEmail, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File exceeds 10 MB limit");
        }

        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String cleanDisplayName = rawName.substring(
                Math.max(rawName.lastIndexOf('/'), rawName.lastIndexOf('\\')) + 1);
        if (cleanDisplayName.isBlank()) {
            cleanDisplayName = "document";
        }

        String lowerName = cleanDisplayName.toLowerCase(Locale.ROOT);
        String contentType = file.getContentType();

        boolean isPdf = lowerName.endsWith(".pdf");
        boolean isTxt = lowerName.endsWith(".txt");
        boolean validMime = contentType != null && ALLOWED_MIME_TYPES.contains(contentType);

        if ((!isPdf && !isTxt) || !validMime) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF and TXT files are allowed");
        }
        if (isPdf && !hasPdfHeader(file)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid PDF file");
        }

        User owner = resolveUser(userEmail);
        String storedFileName = UUID.randomUUID() + (isPdf ? ".pdf" : ".txt");
        Path targetPath = storageRoot.resolve(storedFileName).normalize();

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store file");
        }

        try {
            Document saved = documentRepository.saveAndFlush(
                    new Document(owner, cleanDisplayName, targetPath.toString()));

            ingestionService.processDocument(saved.getId());
            return DocumentResponse.from(saved);
        } catch (RuntimeException e) {
            targetPath.toFile().delete(); // best-effort cleanup if DB fails
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listMyDocuments(String userEmail) {
        User owner = resolveUser(userEmail);
        return documentRepository.findAllByOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(String userEmail, Long documentId) {
        User owner = resolveUser(userEmail);
        Document doc = documentRepository.findByIdAndOwnerId(documentId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        return DocumentResponse.from(doc);
    }

    @Transactional
    public void deleteDocument(String userEmail, Long documentId) {
        User owner = resolveUser(userEmail);
        Document doc = documentRepository.findByIdAndOwnerId(documentId, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        try {
            // 1. Delete child chunks first (avoids foreign-key constraint error)
            chunkRepository.deleteAllByDocumentId(doc.getId());
            // 2. Delete & flush parent document row
            documentRepository.delete(doc);
            documentRepository.flush();
            // 3. Delete physical file from disk
            Files.deleteIfExists(Paths.get(doc.getStoragePath()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete file from disk");
        }
    }

    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private boolean hasPdfHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(5);
            return "%PDF-".equals(new String(header, StandardCharsets.US_ASCII));
        } catch (IOException e) {
            return false;
        }
    }
}
