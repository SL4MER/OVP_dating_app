package com.dating.dto;

import com.dating.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Полное представление пользователя для него самого и для администратора
 * (включает логин, email, статистику посещений и роли).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String city;
    private String aboutMe;
    private String avatarPath;
    private Integer visitCount;
    private LocalDateTime lastVisit;
    private LocalDateTime createdAt;
    private Set<String> roles;

    /**
     * Создаёт DTO по сущности пользователя.
     *
     * @param user сущность пользователя
     * @return данные пользователя вместе с названиями его ролей
     */
    public static UserDto from(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .age(user.getAge())
                .gender(user.getGender())
                .city(user.getCity())
                .aboutMe(user.getAboutMe())
                .avatarPath(user.getAvatarPath())
                .visitCount(user.getVisitCount())
                .lastVisit(user.getLastVisit())
                .createdAt(user.getCreatedAt())
                .roles(user.roleNames())
                .build();
    }
}
