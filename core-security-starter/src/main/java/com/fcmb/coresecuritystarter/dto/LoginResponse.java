package com.fcmb.coresecuritystarter.dto;

import java.time.Instant;
import java.util.List;

public record LoginResponse(
        String token,
        Instant expiresAt,
        String userId,
        String username,
        List<String> roles
) {
}

