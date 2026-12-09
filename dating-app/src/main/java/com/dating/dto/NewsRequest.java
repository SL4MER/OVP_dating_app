package com.dating.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NewsRequest {
    @NotBlank(message = "Заголовок обязателен")
    private String title;

    @NotBlank(message = "Содержание обязательно")
    private String content;
}
