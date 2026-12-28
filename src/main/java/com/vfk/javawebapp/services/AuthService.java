package com.vfk.javawebapp.services;

import com.vfk.javawebapp.dto.LoginRequest;
import com.vfk.javawebapp.dto.TokenResponse;
import com.vfk.javawebapp.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       RefreshTokenService refreshTokens) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
    }

    public TokenResponse login(LoginRequest request) {
        String cleanEmail = request.email().trim().toLowerCase(Locale.ROOT);
        var user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return issue(user.getEmail());
    }

    @Transactional
    public TokenResponse refresh(String raw) {
        return issue(refreshTokens.consume(raw));
    }

    public void logout(String raw) {
        refreshTokens.revoke(raw);
    }

    private TokenResponse issue(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return new TokenResponse(
                jwtService.generateToken(email, user.getRole()),
                refreshTokens.create(email)
        );
    }
}
