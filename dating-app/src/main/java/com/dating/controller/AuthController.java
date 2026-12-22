package com.dating.controller;

import com.dating.dto.JwtResponse;
import com.dating.dto.LoginRequest;
import com.dating.dto.RegistrationRequest;
import com.dating.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер регистрации и входа (префикс {@code /api/auth}).
 * Эндпоинты открыты для всех, токен не требуется.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Регистрирует нового пользователя с ролью USER и сразу выдаёт ему JWT-токен.
     * Эндпоинт: {@code POST /api/auth/register}; доступен всем.
     *
     * @param request данные регистрации (прошедшие проверку)
     * @return токен и основные данные созданного пользователя
     * @throws com.dating.exception.DuplicateResourceException если имя пользователя или email уже заняты
     */
    @PostMapping("/register")
    public JwtResponse register(@Valid @RequestBody RegistrationRequest request) {
        return authService.register(request);
    }

    /**
     * Выполняет вход по имени пользователя и паролю и выдаёт JWT-токен.
     * Эндпоинт: {@code POST /api/auth/login}; доступен всем.
     * Неудачные попытки считаются отдельно для пары «IP-адрес + имя пользователя»;
     * при превышении лимита вход временно блокируется.
     *
     * @param request     имя пользователя и пароль
     * @param httpRequest HTTP-запрос, из которого берётся IP-адрес клиента
     * @return токен и основные данные пользователя
     * @throws com.dating.exception.TooManyRequestsException если слишком много неудачных попыток входа
     */
    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return authService.login(request, httpRequest.getRemoteAddr());
    }
}
