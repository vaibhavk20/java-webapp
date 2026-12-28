package com.vfk.javawebapp.services;

import com.vfk.javawebapp.entities.RefreshToken;
import com.vfk.javawebapp.repositories.RefreshTokenRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repo;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public String create(String email) {
        repo.deleteByEmail(email); // <-- Wipes all previous sessions for this user!

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);                      // unguessable
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repo.save(new RefreshToken(hash(raw), email, Instant.now().plus(7, ChronoUnit.DAYS)));
        return raw;                                   // only the client gets this
    }

    @Transactional
    public String consume(String raw) {               // each token works once
        String hash = hash(raw);
        RefreshToken token = repo.findByTokenHash(hash).orElseThrow(this::invalid);
        if (repo.deleteByHash(hash) != 1 || token.getExpiresAt().isBefore(Instant.now())) {
            throw invalid();
        }
        return token.getEmail();
    }

    @Transactional
    public void revoke(String raw) {
        if (raw != null && !raw.isBlank()) {
            repo.deleteByHash(hash(raw));
        }
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }

    private String hash(String raw) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
