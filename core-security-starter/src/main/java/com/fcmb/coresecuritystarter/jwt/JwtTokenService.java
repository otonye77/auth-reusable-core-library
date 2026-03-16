package com.fcmb.coresecuritystarter.jwt;

import com.fcmb.coresecuritystarter.config.CoreSecurityProperties;
import com.fcmb.coresecuritystarter.user.CoreUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class JwtTokenService {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLES = "roles";

    private final CoreSecurityProperties props;
    private final Clock clock;
    private final SecretKey key;

    public JwtTokenService(CoreSecurityProperties props, Clock clock) {
        this.props = Objects.requireNonNull(props, "props");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.key = Keys.hmacShaKeyFor(props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        Instant now = Instant.now(clock);
        Instant expiry = now.plus(props.getJwt().getExpiry());

        String username = authentication.getName();
        String userId = extractUserId(authentication);
        List<String> roles = extractRoles(authentication.getAuthorities());

        return Jwts.builder()
                .issuer(props.getJwt().getIssuer())
                .subject(username)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(expiry))
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_ROLES, roles)
                .signWith(key)
                .compact();
    }

    public JwtClaims validateAndParse(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(props.getJwt().getIssuer())
                .build()
                .parseSignedClaims(token);

        Claims body = jws.getPayload();
        Instant expiresAt = body.getExpiration().toInstant();

        @SuppressWarnings("unchecked")
        List<String> roles = body.get(CLAIM_ROLES, List.class);

        return new JwtClaims(
                body.get(CLAIM_USER_ID, String.class),
                body.get(CLAIM_USERNAME, String.class),
                roles == null ? List.of() : roles,
                expiresAt
        );
    }

    private static List<String> extractRoles(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null) {
            return List.of();
        }
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(Objects::nonNull)
                .toList();
    }

    private static String extractUserId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CoreUserDetails cud) {
            return cud.getUserId();
        }
        return null;
    }
}

