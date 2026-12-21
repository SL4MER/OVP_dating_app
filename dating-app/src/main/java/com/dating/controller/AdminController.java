package com.dating.controller;

import com.dating.dto.AdminUserUpdateRequest;
import com.dating.dto.UserDto;
import com.dating.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST-контроллер управления пользователями (префикс {@code /api/admin}).
 * Все методы доступны только администратору (роль ADMIN): это проверяется и в
 * {@code SecurityConfig}, и аннотацией {@code @PreAuthorize} на классе.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    /**
     * Возвращает список всех пользователей со всеми данными профиля.
     * Эндпоинт: {@code GET /api/admin/users}; доступен только администратору.
     *
     * @return список всех пользователей
     */
    @GetMapping("/users")
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * Возвращает пользователя по идентификатору.
     * Эндпоинт: {@code GET /api/admin/users/{id}}; доступен только администратору.
     *
     * @param id идентификатор пользователя
     * @return данные пользователя
     * @throws com.dating.exception.ResourceNotFoundException если пользователь не найден (ответ 404)
     */
    @GetMapping("/users/{id}")
    public UserDto getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    /**
     * Обновляет профиль пользователя и, если переданы роли, его роли.
     * Эндпоинт: {@code PUT /api/admin/users/{id}}; доступен только администратору.
     * Изменяются только переданные (не {@code null}) поля. Администратор не может снять роль ADMIN
     * с самого себя, а у пользователя всегда должна остаться хотя бы одна роль.
     *
     * @param id             идентификатор изменяемого пользователя
     * @param request        новые значения полей профиля и, при необходимости, набор ролей
     * @param authentication текущий администратор, выполняющий запрос
     * @return обновлённые данные пользователя
     */
    @PutMapping("/users/{id}")
    public UserDto updateUser(@PathVariable("id") Long id,
                              @Valid @RequestBody AdminUserUpdateRequest request,
                              Authentication authentication) {
        return userService.adminUpdateUser(id, request, authentication.getName());
    }

    /**
     * Удаляет пользователя вместе с его загруженными файлами; его новости остаются, но без автора.
     * Эндпоинт: {@code DELETE /api/admin/users/{id}}; доступен только администратору.
     * Удалить собственный аккаунт нельзя.
     *
     * @param id             идентификатор удаляемого пользователя
     * @param authentication текущий администратор, выполняющий запрос
     */
    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable("id") Long id, Authentication authentication) {
        userService.deleteUser(id, authentication.getName());
    }

    /**
     * Назначает пользователю роли. Ведёт себя так же, как {@link #updateUser}; оставлен отдельным
     * эндпоинтом для совместимости API.
     * Эндпоинт: {@code PUT /api/admin/users/{id}/roles}; доступен только администратору.
     *
     * @param id             идентификатор пользователя
     * @param request        новые значения полей профиля и набор ролей
     * @param authentication текущий администратор, выполняющий запрос
     * @return обновлённые данные пользователя
     */
    @PutMapping("/users/{id}/roles")
    public UserDto assignRoles(@PathVariable("id") Long id,
                               @Valid @RequestBody AdminUserUpdateRequest request,
                               Authentication authentication) {
        return userService.adminUpdateUser(id, request, authentication.getName());
    }
}
