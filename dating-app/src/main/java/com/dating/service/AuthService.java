package com.dating.service;

import com.dating.dto.JwtResponse;
import com.dating.dto.LoginRequest;
import com.dating.dto.RegistrationRequest;
import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.entity.User;
import com.dating.exception.BadRequestException;
import com.dating.exception.DuplicateResourceException;
import com.dating.exception.TooManyRequestsException;
import com.dating.repository.RoleRepository;
import com.dating.repository.UserRepository;
import com.dating.security.JwtTokenProvider;
import com.dating.security.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Сервис аутентификации: регистрация новых пользователей и вход в систему.
 * В обоих случаях в ответ выдаётся JWT-токен вместе с данными пользователя.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** BCrypt учитывает только первые 72 байта пароля; более длинные пароли не принимаются. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final LoginAttemptService loginAttempts;

    /**
     * Регистрирует нового пользователя с ролью {@code ROLE_USER} и сразу выдаёт ему токен.
     * Email приводится к нижнему регистру и обрезается по краям, пароль сохраняется только в виде хэша.
     *
     * @param request данные регистрации
     * @return JWT-токен и данные созданного пользователя
     * @throws DuplicateResourceException если имя пользователя или email уже заняты
     *                                    (сравнение без учёта регистра)
     * @throws BadRequestException        если пароль длиннее 72 байт (кириллица занимает 2 байта на символ)
     */
    @Transactional
    public JwtResponse register(RegistrationRequest request) {
        if (isTooLongForBcrypt(request.getPassword())) {
            throw new BadRequestException("Пароль слишком длинный: максимум 72 байта (кириллица — 2 байта на символ)");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new DuplicateResourceException("Имя пользователя уже занято");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email уже зарегистрирован");
        }

        Role userRole = roleRepository.findByNameOrThrow(RoleName.ROLE_USER);
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(email)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .age(request.getAge())
                .gender(request.getGender())
                .city(request.getCity())
                .aboutMe(request.getAboutMe())
                .roles(roles)
                .build());

        return JwtResponse.bearer(tokenProvider.generateToken(user.getUsername()), user);
    }

    /**
     * Выполняет вход по имени пользователя и паролю, увеличивает счётчик посещений
     * и выдаёт JWT-токен. Для защиты от перебора пароля неудачные попытки считаются
     * отдельно для каждой пары «IP-адрес + имя пользователя».
     *
     * @param request  имя пользователя и пароль
     * @param clientIp адрес вызывающей стороны; неудачные попытки считаются по паре (ip, username)
     * @return JWT-токен и данные пользователя
     * @throws TooManyRequestsException если для этой пары уже накопилось слишком много неудачных попыток
     * @throws AuthenticationException  если имя пользователя или пароль неверны
     *                                  (глобальный обработчик превращает это в ответ 401)
     */
    @Transactional
    public JwtResponse login(LoginRequest request, String clientIp) {
        String attemptKey = clientIp + "|" + request.getUsername().toLowerCase(Locale.ROOT);
        if (loginAttempts.isBlocked(attemptKey)) {
            throw new TooManyRequestsException("Слишком много неудачных попыток входа. Повторите позже");
        }
        if (isTooLongForBcrypt(request.getPassword())) {
            // Такой пароль не мог быть сохранён при регистрации, поэтому он заведомо неверный.
            loginAttempts.recordFailure(attemptKey);
            throw new BadCredentialsException("Неверный пароль");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (AuthenticationException e) {
            loginAttempts.recordFailure(attemptKey);
            throw e; // BadCredentialsException глобальный обработчик превращает в ответ 401
        }
        loginAttempts.recordSuccess(attemptKey);

        User user = userRepository.findByUsernameOrThrow(request.getUsername());
        user.incrementVisitCount(); // сохраняется при коммите транзакции

        return JwtResponse.bearer(tokenProvider.generateToken(user.getUsername()), user);
    }

    /**
     * Проверяет, что пароль не помещается в лимит BCrypt (72 байта в кодировке UTF-8).
     *
     * @param password пароль в открытом виде
     * @return {@code true}, если пароль слишком длинный
     */
    private static boolean isTooLongForBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }
}
