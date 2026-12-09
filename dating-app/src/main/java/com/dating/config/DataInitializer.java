package com.dating.config;

import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.entity.User;
import com.dating.repository.RoleRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create roles if they don't exist
        if (roleRepository.count() == 0) {
            roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build());
            roleRepository.save(Role.builder().name(RoleName.ROLE_MODERATOR).build());
            roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build());
        }

        // Create admin user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@dating.com")
                    .firstName("Админ")
                    .lastName("Системы")
                    .build();

            Set<Role> roles = new HashSet<>();
            roles.add(roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow());
            roles.add(roleRepository.findByName(RoleName.ROLE_MODERATOR).orElseThrow());
            roles.add(roleRepository.findByName(RoleName.ROLE_USER).orElseThrow());
            admin.setRoles(roles);

            userRepository.save(admin);
        }
    }
}
