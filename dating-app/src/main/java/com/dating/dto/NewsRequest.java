package com.dating.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Запрос на создание или изменение новости. */
@Data
public class NewsRequest {
    /** Заголовок новости. */
    @NotBlank(message = "Заголовок обязателен")
    private String title;

    /** Текст новости. */
    @NotBlank(message = "Содержание обязательно")
    private String content;
}
