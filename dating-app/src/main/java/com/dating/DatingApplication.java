package com.dating;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения знакомств: класс включает автоконфигурацию Spring Boot
 * и сканирование компонентов пакета {@code com.dating}.
 */
@SpringBootApplication
public class DatingApplication {
    /**
     * Запускает приложение Spring Boot.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(DatingApplication.class, args);
    }
}
