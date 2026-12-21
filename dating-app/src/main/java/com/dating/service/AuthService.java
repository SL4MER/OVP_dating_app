package com.dating.service;

import com.dating.dto.JwtResponse;
import com.dating.dto.LoginRequest;
import com.dating.dto.RegistrationRequest;
import com.dating.entity.Role;
import com.dating.entity.Role.RoleName;
import com.dating.entity.User;
import com.dating.exception.DuplicateResourceException;
import com.dating.exception.TooManyRequestsException;
import com.dating.repository.RoleRepository;
import com.dating.repository.UserRepository;
import com.dating.security.JwtTokenProvider;
import com.dating.security.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Registration and login. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final LoginAttemptService loginAttempts;

    @Transactional
    public JwtResponse register(RegistrationRequest request) {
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
     * @param clientIp address of the caller; failed attempts are counted per (ip, username)
     */
    @Transactional
    public JwtResponse login(LoginRequest request, String clientIp) {
        String attemptKey = clientIp + "|" + request.getUsername().toLowerCase(Locale.ROOT);
        if (loginAttempts.isBlocked(attemptKey)) {
            throw new TooManyRequestsException("Слишком много неудачных попыток входа. Повторите позже");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (AuthenticationException e) {
            loginAttempts.recordFailure(attemptKey);
            throw e; // BadCredentialsException is turned into a 401 by the global handler
        }
        loginAttempts.recordSuccess(attemptKey);

        User user = userRepository.findByUsernameOrThrow(request.getUsername());
        user.incrementVisitCount(); // persisted when the transaction commits

        return JwtResponse.bearer(tokenProvider.generateToken(user.getUsername()), user);
    }
}
