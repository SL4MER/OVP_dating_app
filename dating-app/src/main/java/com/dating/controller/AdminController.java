package com.dating.controller;

import com.dating.dto.AdminUserUpdateRequest;
import com.dating.dto.UserDto;
import com.dating.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public UserDto getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @PutMapping("/users/{id}")
    public UserDto updateUser(@PathVariable("id") Long id,
                              @Valid @RequestBody AdminUserUpdateRequest request,
                              Authentication authentication) {
        return userService.adminUpdateUser(id, request, authentication.getName());
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable("id") Long id, Authentication authentication) {
        userService.deleteUser(id, authentication.getName());
    }

    /** Same behaviour as {@link #updateUser}; kept as a separate endpoint for API compatibility. */
    @PutMapping("/users/{id}/roles")
    public UserDto assignRoles(@PathVariable("id") Long id,
                               @Valid @RequestBody AdminUserUpdateRequest request,
                               Authentication authentication) {
        return userService.adminUpdateUser(id, request, authentication.getName());
    }
}
