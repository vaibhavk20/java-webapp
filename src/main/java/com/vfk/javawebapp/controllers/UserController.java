package com.vfk.javawebapp.controllers;

import com.vfk.javawebapp.dto.RegisterRequest;
import com.vfk.javawebapp.dto.UserCountResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.vfk.javawebapp.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request.email(),request.password());
    }

    @GetMapping("/count")
    public UserCountResponse count() {
        return new UserCountResponse(userService.getAllUserCount());
    }
}
