package com.dating.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Фильтр, который читает JWT из заголовка {@code Authorization: Bearer ...} и, если токен действителен,
 * аутентифицирует пользователя в {@link SecurityContextHolder}. Запрос без токена или с неверным токеном
 * не отклоняется фильтром, а продолжает путь как анонимный; доступ решают правила {@link SecurityConfig}.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Префикс значения заголовка Authorization для JWT-токена. */
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    /**
     * Пытается аутентифицировать запрос по JWT и передаёт его дальше по цепочке фильтров.
     * Любые ошибки при аутентификации не прерывают запрос: пользователь просто остаётся анонимным.
     *
     * @param request входящий HTTP-запрос
     * @param response HTTP-ответ
     * @param filterChain цепочка фильтров
     * @throws ServletException при ошибке в последующих фильтрах
     * @throws IOException при ошибке ввода-вывода в последующих фильтрах
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            extractToken(request)
                    .flatMap(tokenProvider::getUsernameIfValid)
                    .ifPresent(username -> authenticate(username, request));
        } catch (UsernameNotFoundException ex) {
            // Действительный токен удалённой учётной записи: считаем пользователя анонимным, без лишнего шума в логе.
            logger.debug("Токен принадлежит несуществующему пользователю");
        } catch (Exception ex) {
            logger.error("Не удалось установить аутентификацию пользователя", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Загружает пользователя по имени и помещает его аутентификацию в контекст безопасности текущего запроса.
     *
     * @param username имя пользователя из токена
     * @param request текущий HTTP-запрос (используется для сведений об аутентификации)
     */
    private void authenticate(String username, HttpServletRequest request) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * Извлекает JWT из заголовка Authorization, если он имеет вид {@code Bearer <токен>}.
     *
     * @param request входящий HTTP-запрос
     * @return токен или пустой {@link Optional}, если заголовка нет, префикс неверный или токен пустой
     */
    private Optional<String> extractToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length());
            if (StringUtils.hasText(token)) {
                return Optional.of(token);
            }
        }
        return Optional.empty();
    }
}
