package com.fcmb.coresecuritystarter.web;

import com.fcmb.coresecuritystarter.dto.LoginRequest;
import com.fcmb.coresecuritystarter.dto.LoginResponse;
import com.fcmb.coresecuritystarter.jwt.JwtClaims;
import com.fcmb.coresecuritystarter.jwt.JwtTokenService;
import com.fcmb.coresecuritystarter.user.CoreUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenService tokenService) {
        this.authenticationManager = Objects.requireNonNull(authenticationManager, "authenticationManager");
        this.tokenService = Objects.requireNonNull(tokenService, "tokenService");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null || request.username() == null || request.password() == null) {
            throw new IllegalArgumentException("username and password are required");
        }

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        String token = tokenService.generateToken(auth);
        JwtClaims claims = tokenService.validateAndParse(token);

        return ResponseEntity.ok(new LoginResponse(
                token,
                claims.expiresAt(),
                extractUserId(auth),
                claims.username(),
                extractRoles(auth)
        ));
    }

    private static String extractUserId(Authentication auth) {
        if (auth == null) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof CoreUserDetails cud) {
            return cud.getUserId();
        }
        return null;
    }

    private static List<String> extractRoles(Authentication auth) {
        if (auth == null) {
            return List.of();
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(Objects::nonNull)
                .toList();
    }
}

