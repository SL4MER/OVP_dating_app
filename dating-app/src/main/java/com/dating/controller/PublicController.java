package com.dating.controller;

import com.dating.dto.PublicProfileDto;
import com.dating.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Эндпоинты, открытые для всех (префикс {@code /api/public}). Возвращают только {@link PublicProfileDto}, но никогда не приватные данные пользователя. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final UserService userService;

    /**
     * Возвращает публичные профили пользователей для общей ленты.
     * Эндпоинт: {@code GET /api/public/profiles}; доступен всем без авторизации.
     * В список попадают только аккаунты с ролью USER: служебные аккаунты администраторов и
     * модераторов скрыты.
     *
     * @return список публичных профилей
     */
    @GetMapping("/profiles")
    public List<PublicProfileDto> getAllProfiles() {
        return userService.getPublicProfiles();
    }

    /**
     * Возвращает публичный профиль пользователя по идентификатору.
     * Эндпоинт: {@code GET /api/public/profiles/{id}}; доступен всем без авторизации.
     *
     * @param id идентификатор пользователя
     * @return публичные данные профиля
     * @throws com.dating.exception.ResourceNotFoundException если пользователя нет или у него нет роли USER (ответ 404)
     */
    @GetMapping("/profiles/{id}")
    public PublicProfileDto getProfileById(@PathVariable("id") Long id) {
        return userService.getPublicProfile(id);
    }
}
