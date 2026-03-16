package com.fcmb.coresecuritystarter.jwt;

import java.time.Instant;
import java.util.List;

public record JwtClaims(
        String userId,
        String username,
        List<String> roles,
        Instant expiresAt
) {
}

