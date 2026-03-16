package com.fcmb.sample.config;

import com.fcmb.sample.domain.AppUser;
import com.fcmb.sample.repo.AppUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }

        users.save(new AppUser(
                "u-100",
                "user",
                passwordEncoder.encode("password"),
                Set.of("USER")
        ));

        users.save(new AppUser(
                "u-200",
                "admin",
                passwordEncoder.encode("password"),
                Set.of("USER", "ADMIN")
        ));
    }
}

