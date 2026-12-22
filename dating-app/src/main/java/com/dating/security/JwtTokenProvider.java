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

/** Создаёт и проверяет JWT-токены, подписанные ключом HMAC. */
@Slf4j
@Component
public class JwtTokenProvider {

    /** Минимальная длина секрета подписи в байтах. */
    private static final int MIN_SECRET_LENGTH = 32;

    /** Ключ, которым подписываются и проверяются токены. */
    private final SecretKey signingKey;
    /** Срок жизни токена в миллисекундах. */
    private final long expirationMillis;

    /**
     * Создаёт провайдер токенов.
     *
     * @param secret секрет подписи из настройки {@code app.jwt.secret} (JWT_SECRET); если пуст, ключ генерируется случайно
     * @param expirationMillis срок жизни токена в миллисекундах (настройка {@code app.jwt.expiration})
     */
    public JwtTokenProvider(@Value("${app.jwt.secret:}") String secret,
                            @Value("${app.jwt.expiration}") long expirationMillis) {
        this.signingKey = createSigningKey(secret);
        this.expirationMillis = expirationMillis;
    }

    /**
     * Создаёт ключ подписи из секрета.
     * Секрет в репозитории не хранится. Если JWT_SECRET не задан, при каждом запуске генерируется случайный ключ:
     * приложение работает, но после перезапуска всем пользователям придётся войти заново.
     *
     * @param secret секрет из настроек (может быть пустым)
     * @return ключ для подписи токенов
     * @throws IllegalStateException если секрет задан, но короче {@value #MIN_SECRET_LENGTH} байт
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

    /**
     * Выдаёт подписанный токен для пользователя со сроком действия, заданным в настройках.
     *
     * @param username имя пользователя, которое сохраняется в токене как subject
     * @return JWT в компактном строковом виде
     */
    public String generateToken(String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Возвращает имя пользователя из токена или пустой результат, если токен недействителен или просрочен.
     *
     * @param token JWT в строковом виде
     * @return имя пользователя (subject) или пустой {@link Optional}
     */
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
