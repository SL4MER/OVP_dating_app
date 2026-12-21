package com.dating.dto;

import com.dating.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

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
