package com.dating.controller;

import com.dating.dto.UserDto;
import com.dating.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final UserService userService;

    @GetMapping("/profiles")
    public ResponseEntity<List<UserDto>> getAllProfiles() {
        return ResponseEntity.ok(userService.getAllProfiles());
    }

    @GetMapping("/profiles/{id}")
    public ResponseEntity<UserDto> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
