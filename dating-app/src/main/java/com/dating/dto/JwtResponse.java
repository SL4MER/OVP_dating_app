package com.dating.dto;

import com.dating.entity.User;

/** Response of the login / register endpoints. {@code role} is a comma-separated list of role names. */
public record JwtResponse(String token, String type, Long id, String username, String email, String role) {

    private static final String BEARER = "Bearer";

    public static JwtResponse bearer(String token, User user) {
        return new JwtResponse(
                token,
                BEARER,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                String.join(",", user.roleNames()));
    }
}
