package com.dating.controller;

import com.dating.dto.UserDto;
import com.dating.dto.UserUpdateRequest;
import com.dating.entity.FileEntity;
import com.dating.service.FileService;
import com.dating.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getProfile(Authentication authentication) {
        UserDto user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserDto> updateProfile(Authentication authentication,
                                                  @RequestBody UserUpdateRequest request) {
        UserDto updated = userService.updateUser(authentication.getName(), request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/avatar")
    public ResponseEntity<Map<String, String>> uploadAvatar(Authentication authentication,
                                                             @RequestParam("file") MultipartFile file) throws IOException {
        FileEntity fileEntity = fileService.uploadFile(file, authentication.getName());
        userService.setAvatar(authentication.getName(), fileEntity.getFilePath());
        return ResponseEntity.ok(Map.of("path", fileEntity.getFilePath()));
    }

    @PostMapping("/files")
    public ResponseEntity<FileEntity> uploadFile(Authentication authentication,
                                                  @RequestParam("file") MultipartFile file) throws IOException {
        FileEntity fileEntity = fileService.uploadFile(file, authentication.getName());
        return ResponseEntity.ok(fileEntity);
    }

    @GetMapping("/files")
    public ResponseEntity<List<FileEntity>> getFiles(Authentication authentication) {
        List<FileEntity> files = fileService.getUserFiles(authentication.getName());
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        fileService.deleteFile(fileId);
        return ResponseEntity.ok().build();
    }
}
