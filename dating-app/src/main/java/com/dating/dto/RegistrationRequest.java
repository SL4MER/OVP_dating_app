package com.dating.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Запрос на регистрацию нового пользователя. */
@Data
public class RegistrationRequest {
    @NotBlank(message = "Имя пользователя обязательно")
    @Size(min = 3, max = 50, message = "Имя пользователя должно содержать от 3 до 50 символов")
    private String username;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный email")
    @Size(max = 100, message = "Email слишком длинный (максимум 100 символов)")
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, max = 100, message = "Пароль должен содержать от 6 до 100 символов")
    private String password;

    @Size(max = 100, message = "Имя слишком длинное (максимум 100 символов)")
    private String firstName;

    @Size(max = 100, message = "Фамилия слишком длинная (максимум 100 символов)")
    private String lastName;

    @Min(value = 18, message = "Регистрация доступна с 18 лет")
    @Max(value = 100, message = "Некорректный возраст")
    private Integer age;

    @NotBlank(message = "Укажите пол")
    @Pattern(regexp = "^(male|female)$", message = "Некорректное значение пола")
    private String gender;

    @Size(max = 100, message = "Название города слишком длинное (максимум 100 символов)")
    private String city;

    @Size(max = 5000, message = "Текст «О себе» слишком длинный (максимум 5000 символов)")
    private String aboutMe;
}
