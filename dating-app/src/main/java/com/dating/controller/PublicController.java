package com.dating.controller;

import com.dating.dto.PublicProfileDto;
import com.dating.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints open to everyone. They only ever return {@link PublicProfileDto}, never private user data. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final UserService userService;

    @GetMapping("/profiles")
    public List<PublicProfileDto> getAllProfiles() {
        return userService.getPublicProfiles();
    }

    @GetMapping("/profiles/{id}")
    public PublicProfileDto getProfileById(@PathVariable("id") Long id) {
        return userService.getPublicProfile(id);
    }
}
