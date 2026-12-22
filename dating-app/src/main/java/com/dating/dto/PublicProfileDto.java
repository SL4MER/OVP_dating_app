package com.dating.dto;

import com.dating.entity.User;

import java.time.LocalDateTime;

/**
 * То, что анонимные посетители могут видеть о пользователе. Намеренно не содержит имя для входа,
 * email, роли, статистику посещений и всё остальное, что является приватным или может пригодиться злоумышленнику.
 *
 * @param id         идентификатор пользователя
 * @param firstName  имя
 * @param lastName   фамилия
 * @param age        возраст
 * @param gender     пол ({@code male} или {@code female})
 * @param city       город
 * @param aboutMe    текст «О себе»
 * @param avatarPath путь к аватару
 * @param createdAt  время регистрации
 */
public record PublicProfileDto(
        Long id,
        String firstName,
        String lastName,
        Integer age,
        String gender,
        String city,
        String aboutMe,
        String avatarPath,
        LocalDateTime createdAt) {

    /**
     * Создаёт публичный профиль по пользователю, копируя только безопасные поля.
     *
     * @param user пользователь
     * @return публичное представление профиля
     */
    public static PublicProfileDto from(User user) {
        return new PublicProfileDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getAge(),
                user.getGender(),
                user.getCity(),
                user.getAboutMe(),
                user.getAvatarPath(),
                user.getCreatedAt());
    }
}
