package com.dating.security;

import com.dating.config.WebConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/** Конфигурация Spring Security: публичные и защищённые адреса, JWT без сессий, CORS и бины аутентификации. */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /** Адреса, доступные без аутентификации: авторизация, публичное API, загруженные файлы, страница ошибки и статика фронтенда. */
    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/**",
            "/api/public/**",
            "/uploads/**",
            "/error",
            "/", "/index.html", "/static/**", "/css/**", "/js/**", "/images/**"
    };

    /** Источники (origin), которым разрешены кросс-доменные запросы. */
    /**
     * Политика Content-Security-Policy: ресурсы только с собственного сайта (плюс шрифты Google Fonts);
     * inline-скрипты разрешены, потому что обработчики onclick/onsubmit заданы прямо в index.html.
     * Запрещены встраивание сайта во фреймы, смена базового адреса и отправка форм на чужие адреса.
     */
    private static final String CONTENT_SECURITY_POLICY = "default-src 'self'; "
            + "script-src 'self' 'unsafe-inline'; "
            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; "
            + "font-src 'self' https://fonts.gstatic.com; "
            + "img-src 'self' data:; "
            + "connect-src 'self'; "
            + "base-uri 'none'; "
            + "form-action 'self'; "
            + "frame-ancestors 'none'";

    private static final List<String> ALLOWED_ORIGINS =
            List.of("http://localhost:3000", "http://localhost:8080");
    /** HTTP-методы, разрешённые для кросс-доменных запросов. */
    private static final List<String> ALLOWED_METHODS =
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");

    /** Фильтр, аутентифицирующий пользователя по JWT. */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Строит цепочку фильтров безопасности: включает CORS, отключает CSRF, делает сессии без состояния (STATELESS),
     * задаёт правила доступа и подключает JWT-фильтр перед {@link UsernamePasswordAuthenticationFilter}.
     * Доступ к {@code /api/admin/**} разрешён только роли ADMIN, остальные адреса вне публичного списка требуют входа.
     *
     * @param http построитель настроек безопасности HTTP
     * @return цепочка фильтров безопасности
     * @throws Exception при ошибке построения цепочки
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.SAME_ORIGIN)))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                // Страницы фронтенда; что именно посетитель может на них делать, контролирует API.
                .requestMatchers(HttpMethod.GET, WebConfig.PAGE_ROUTES).permitAll()
                // Лента новостей показывается на публичной странице; публично только чтение.
                .requestMatchers(HttpMethod.GET, "/api/news", "/api/news/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            // Отсутствующий / просроченный / неверный токен -> 401 (а не 403), чтобы фронтенд мог отличить
            // «войдите заново» от «у вас нет прав на это действие».
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Задаёт правила CORS: разрешённые источники, методы и заголовки, а также передачу учётных данных для всех путей.
     *
     * @return источник конфигурации CORS
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(ALLOWED_ORIGINS);
        configuration.setAllowedMethods(ALLOWED_METHODS);
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Кодировщик паролей на основе BCrypt.
     *
     * @return кодировщик паролей
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Предоставляет менеджер аутентификации Spring Security (используется при входе пользователя).
     *
     * @param authConfig конфигурация аутентификации Spring Security
     * @return менеджер аутентификации
     * @throws Exception если менеджер не удалось получить
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
