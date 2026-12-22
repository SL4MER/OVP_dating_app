package com.dating.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Запрос на вход: имя пользователя и пароль. */
@Data
public class LoginRequest {
    /** Имя пользователя. */
    @NotBlank(message = "Имя пользователя обязательно")
    private String username;

    /** Пароль в открытом виде (на сервере сравнивается с хешем). */
    @NotBlank(message = "Пароль обязателен")
    private String password;
}
