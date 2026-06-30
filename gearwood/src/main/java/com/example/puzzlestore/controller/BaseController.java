package com.example.puzzlestore.controller;

import com.example.puzzlestore.entity.User;
import com.example.puzzlestore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@RequiredArgsConstructor
public abstract class BaseController {

    protected final UserRepository userRepository;

    protected Optional<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        return userRepository.findByEmail(auth.getName());
    }

    protected User requireCurrentUser() {
        return getCurrentUser().orElseThrow(() -> new RuntimeException("User not authenticated"));
    }
}
