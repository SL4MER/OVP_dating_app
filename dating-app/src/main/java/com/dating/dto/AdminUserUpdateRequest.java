package com.dating.dto;

import lombok.Data;
import java.util.Set;

@Data
public class AdminUserUpdateRequest {
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String city;
    private String aboutMe;
    private Set<String> roles;
}
