package com.dating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Поля профиля, которые пользователь может изменять. Поля, не переданные в запросе
 * ({@code null}), остаются без изменений.
 */
@Data
public class UserUpdateRequest {

    @Size(max = 100, message = "Имя слишком длинное (максимум 100 символов)")
    private String firstName;

    @Size(max = 100, message = "Фамилия слишком длинная (максимум 100 символов)")
    private String lastName;

    @Min(value = 18, message = "Возраст должен быть не меньше 18")
    @Max(value = 100, message = "Некорректный возраст")
    private Integer age;

    @Pattern(regexp = "^(male|female)$", message = "Некорректное значение пола")
    private String gender;

    @Size(max = 100, message = "Название города слишком длинное (максимум 100 символов)")
    private String city;

    @Size(max = 5000, message = "Текст «О себе» слишком длинный (максимум 5000 символов)")
    private String aboutMe;
}
