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
 * Seeds the database with the roles and the administrator account on startup.
 *
 * The admin password comes from the ADMIN_PASSWORD environment variable. If it is not set, a random
 * password is generated and written to the log once, when the account is created. Setting
 * ADMIN_PASSWORD and restarting also changes the password of an already existing admin account.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_EMAIL = "admin@dating.com";
    /** The password older versions of this project created the admin with. */
    private static final String LEGACY_DEFAULT_PASSWORD = "admin123";
    private static final String PASSWORD_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.password:}")
    private String configuredAdminPassword;

    @Override
    public void run(String... args) {
        createMissingRoles();
        ensureAdminAccount();
    }

    private void createMissingRoles() {
        for (RoleName roleName : RoleName.values()) {
            if (!roleRepository.existsByName(roleName)) {
                roleRepository.save(Role.builder().name(roleName).build());
            }
        }
    }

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

    private static String generatePassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            password.append(PASSWORD_ALPHABET.charAt(random.nextInt(PASSWORD_ALPHABET.length())));
        }
        return password.toString();
    }
}
