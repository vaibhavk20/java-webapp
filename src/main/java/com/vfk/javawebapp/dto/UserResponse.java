package com.vfk.javawebapp.dto;

import com.vfk.javawebapp.entities.Role;
import com.vfk.javawebapp.entities.User;

public record UserResponse(
        Long id,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
