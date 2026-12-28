package com.vfk.javawebapp.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
