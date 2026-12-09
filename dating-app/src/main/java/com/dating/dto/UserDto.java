package com.dating.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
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
}
