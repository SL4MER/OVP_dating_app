package com.dating.dto;

import com.dating.entity.User;

import java.time.LocalDateTime;

/**
 * What anonymous visitors may see about a user. Deliberately leaves out the login name,
 * email, roles, visit statistics and anything else that is private or useful to an attacker.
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
