package com.dating.controller;

import com.dating.dto.FileDto;
import com.dating.dto.UploadResponse;
import com.dating.dto.UserDto;
import com.dating.dto.UserUpdateRequest;
import com.dating.service.FileService;
import com.dating.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    @GetMapping("/profile")
    public UserDto getProfile(Authentication authentication) {
        return userService.getCurrentUser(authentication.getName());
    }

    @PutMapping("/profile")
    public UserDto updateProfile(Authentication authentication, @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateUser(authentication.getName(), request);
    }

    @PostMapping("/avatar")
    public UploadResponse uploadAvatar(Authentication authentication, @RequestParam("file") MultipartFile file) {
        FileDto uploaded = fileService.uploadAvatar(file, authentication.getName());
        return new UploadResponse(uploaded.filePath());
    }

    /** Accepts one or several files sent under the same form field name "file". */
    @PostMapping("/files")
    public List<FileDto> uploadFiles(Authentication authentication, @RequestParam("file") List<MultipartFile> files) {
        return fileService.uploadFiles(files, authentication.getName());
    }

    @GetMapping("/files")
    public List<FileDto> getFiles(Authentication authentication) {
        return fileService.getUserFiles(authentication.getName());
    }

    @DeleteMapping("/files/{fileId}")
    public void deleteFile(@PathVariable("fileId") Long fileId, Authentication authentication) {
        fileService.deleteFile(fileId, authentication.getName());
    }
}
