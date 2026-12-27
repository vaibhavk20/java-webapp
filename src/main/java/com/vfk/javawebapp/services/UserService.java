package com.vfk.javawebapp.services;

import com.vfk.javawebapp.config.PasswordConfig;
import com.vfk.javawebapp.entities.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.vfk.javawebapp.repositories.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String register(String email, String password) {
        String clean = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(clean)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        userRepository.save(new User(clean, passwordEncoder.encode(password)));
        return "Registered";
    }

    public long getAllUserCount() {
        return userRepository.count();
    }
}
