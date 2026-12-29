package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.RegisterRequest;
import com.vfk.javawebapp.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request) {
        String email = userService.register(request.email(), request.password());
        return Map.of("email", email);
    }

    @GetMapping("/users/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "email", jwt.getSubject(),
                "role", jwt.getClaimAsString("role")
        );
    }

    @GetMapping("/admin/users/count")
    public Map<String, Long> count() {
        return Map.of("count", userService.countUsers());
    }
}
