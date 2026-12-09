package com.dating.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private Integer age;
    private String gender;
    private String city;
    private String aboutMe;
}
