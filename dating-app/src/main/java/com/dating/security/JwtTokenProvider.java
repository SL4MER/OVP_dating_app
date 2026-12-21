package com.dating.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
public class JwtTokenProvider {

    private static final int MIN_SECRET_LENGTH = 32;

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtTokenProvider(@Value("${app.jwt.secret:}") String secret,
                            @Value("${app.jwt.expiration}") long expirationMillis) {
        this.signingKey = createSigningKey(secret);
        this.expirationMillis = expirationMillis;
    }

    /**
     * No secret is stored in the repository. If JWT_SECRET is not set, a random key is generated
     * on every start: the app works, but everybody has to log in again after a restart.
     */
    private static SecretKey createSigningKey(String secret) {
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET не задан: сгенерирован случайный ключ, все токены перестанут действовать "
                    + "после перезапуска. Задайте переменную окружения JWT_SECRET (не короче {} символов).",
                    MIN_SECRET_LENGTH);
            byte[] random = new byte[64];
            new SecureRandom().nextBytes(random);
            return Keys.hmacShaKeyFor(random);
        }

        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "JWT_SECRET слишком короткий: нужно не меньше " + MIN_SECRET_LENGTH + " символов");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    public String generateToken(String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(signingKey)
                .compact();
    }

    /** Returns the username stored in the token, or empty if the token is invalid or expired. */
    public Optional<String> getUsernameIfValid(String token) {
        try {
            String subject = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Optional.ofNullable(subject);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
