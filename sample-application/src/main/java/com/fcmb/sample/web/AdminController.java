package com.fcmb.sample.web;

import com.fcmb.sample.repo.AppUserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = Objects.requireNonNull(users, "users");
    }

    @GetMapping("/users")
    public List<Map<String, Object>> listUsers() {
        return users.findAll().stream()
                .map(u -> Map.of(
                        "userId", u.getId(),
                        "username", u.getUsername(),
                        "roles", u.getRoles()
                ))
                .toList();
    }
}

