package com.dating.dto;

import com.dating.entity.User;

/**
 * Ответ эндпоинтов входа и регистрации. Поле {@code role} содержит названия ролей через запятую.
 *
 * @param token    JWT-токен для заголовка Authorization
 * @param type     тип токена (всегда {@code Bearer})
 * @param id       идентификатор пользователя
 * @param username имя пользователя
 * @param email    email пользователя
 * @param role     роли пользователя через запятую
 */
public record JwtResponse(String token, String type, Long id, String username, String email, String role) {

    /** Тип токена, возвращаемый клиенту. */
    private static final String BEARER = "Bearer";

    /**
     * Создаёт ответ с токеном типа Bearer и основными данными пользователя.
     * Роли пользователя объединяются в строку через запятую.
     *
     * @param token JWT-токен
     * @param user  пользователь, для которого выдан токен
     * @return ответ для клиента
     */
    public static JwtResponse bearer(String token, User user) {
        return new JwtResponse(
                token,
                BEARER,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                String.join(",", user.roleNames()));
    }
}
