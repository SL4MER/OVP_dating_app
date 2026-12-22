package com.dating.config;

import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.entity.User;
import com.dating.repository.RoleRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Заполняет базу данных при запуске: создаёт роли и учётную запись администратора.
 *
 * Пароль администратора берётся из переменной окружения ADMIN_PASSWORD. Если она не задана,
 * генерируется случайный пароль, который один раз выводится в лог при создании учётной записи.
 * Если задать ADMIN_PASSWORD и перезапустить приложение, пароль уже существующего администратора
 * тоже будет изменён.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_EMAIL = "admin@dating.com";
    /** Пароль, с которым администратор создавался в старых версиях проекта. */
    private static final String LEGACY_DEFAULT_PASSWORD = "admin123";
    /** Алфавит для генерации случайного пароля (без легко путаемых символов: I, O, l, 0, 1). */
    private static final String PASSWORD_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Пароль администратора из настройки {@code app.admin.password} (ADMIN_PASSWORD); пустой, если не задан. */
    @Value("${app.admin.password:}")
    private String configuredAdminPassword;

    /**
     * Выполняется при старте приложения: создаёт недостающие роли и проверяет учётную запись администратора.
     *
     * @param args аргументы командной строки (не используются)
     */
    @Override
    public void run(String... args) {
        createMissingRoles();
        ensureAdminAccount();
    }

    /** Создаёт в базе все роли из {@link RoleName}, которых там ещё нет. */
    private void createMissingRoles() {
        for (RoleName roleName : RoleName.values()) {
            if (!roleRepository.existsByName(roleName)) {
                roleRepository.save(Role.builder().name(roleName).build());
            }
        }
    }

    /**
     * Гарантирует наличие учётной записи администратора.
     * Если пользователь {@code admin} уже есть, он обновляется через
     * {@link #updateExistingAdmin(User, boolean)}; иначе создаётся новый со всеми ролями.
     * Пароль берётся из ADMIN_PASSWORD, а при его отсутствии генерируется случайный и один раз пишется в лог.
     */
    private void ensureAdminAccount() {
        boolean passwordConfigured = configuredAdminPassword != null && !configuredAdminPassword.isBlank();

        User existing = userRepository.findByUsername(ADMIN_USERNAME).orElse(null);
        if (existing != null) {
            updateExistingAdmin(existing, passwordConfigured);
            return;
        }

        String password = passwordConfigured ? configuredAdminPassword : generatePassword();

        Set<Role> allRoles = Arrays.stream(RoleName.values())
                .map(roleRepository::findByNameOrThrow)
                .collect(Collectors.toCollection(HashSet::new));

        userRepository.save(User.builder()
                .username(ADMIN_USERNAME)
                .password(passwordEncoder.encode(password))
                .email(ADMIN_EMAIL)
                .firstName("Админ")
                .lastName("Системы")
                .roles(allRoles)
                .build());

        if (!passwordConfigured) {
            log.warn("Создан администратор '{}' со СЛУЧАЙНЫМ паролем: {}  (показывается один раз; "
                    + "задайте ADMIN_PASSWORD, чтобы выбрать свой)", ADMIN_USERNAME, password);
        }
    }

    /**
     * Обновляет уже существующего администратора.
     * Если ADMIN_PASSWORD задан и отличается от текущего пароля, сохраняет новый пароль.
     * Если не задан, но у администратора всё ещё стандартный пароль старых версий, пишет предупреждение в лог.
     *
     * @param admin существующая учётная запись администратора
     * @param passwordConfigured {@code true}, если пароль задан через ADMIN_PASSWORD
     */
    private void updateExistingAdmin(User admin, boolean passwordConfigured) {
        if (passwordConfigured) {
            if (!passwordEncoder.matches(configuredAdminPassword, admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode(configuredAdminPassword));
                userRepository.save(admin);
                log.info("Пароль администратора '{}' обновлён из ADMIN_PASSWORD", ADMIN_USERNAME);
            }
        } else if (passwordEncoder.matches(LEGACY_DEFAULT_PASSWORD, admin.getPassword())) {
            log.warn("У администратора '{}' всё ещё стандартный пароль! Задайте ADMIN_PASSWORD и перезапустите "
                    + "приложение, чтобы его сменить.", ADMIN_USERNAME);
        }
    }

    /**
     * Генерирует случайный пароль из 16 символов с помощью {@link SecureRandom}.
     *
     * @return сгенерированный пароль в открытом виде
     */
    private static String generatePassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            password.append(PASSWORD_ALPHABET.charAt(random.nextInt(PASSWORD_ALPHABET.length())));
        }
        return password.toString();
    }
}
