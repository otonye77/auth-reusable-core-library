package com.fcmb.sample.web;

import com.fcmb.sample.repo.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final AppUserRepository users;

    public UserController(AppUserRepository users) {
        this.users = Objects.requireNonNull(users, "users");
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        String username = authentication.getName();
        var user = users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "roles", user.getRoles()
        );
    }
}

