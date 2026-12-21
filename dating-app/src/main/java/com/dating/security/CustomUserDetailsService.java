package com.dating.security;

import com.dating.entity.User;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Загружает пользователя из базы данных для Spring Security; роли пользователя становятся его полномочиями. */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Находит пользователя по имени и преобразует его в {@link UserDetails} (имя, хэш пароля, названия ролей).
     *
     * @param username имя пользователя (логин)
     * @return данные пользователя для Spring Security
     * @throws UsernameNotFoundException если пользователь с таким именем не найден
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.roleNames().toArray(String[]::new))
                .build();
    }
}
