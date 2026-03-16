package com.fcmb.sample.security;

import com.fcmb.sample.repo.AppUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class SampleUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public SampleUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository");
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(u -> new SampleUserPrincipal(u.getId(), u.getUsername(), u.getPasswordHash(), u.getRoles()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}

