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

/**
 * REST-контроллер личного кабинета (префикс {@code /api/user}).
 * Все методы требуют авторизации и работают с данными текущего пользователя.
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    /**
     * Возвращает профиль текущего пользователя.
     * Эндпоинт: {@code GET /api/user/profile}; доступен любому авторизованному пользователю.
     *
     * @param authentication текущий пользователь
     * @return данные профиля
     */
    @GetMapping("/profile")
    public UserDto getProfile(Authentication authentication) {
        return userService.getCurrentUser(authentication.getName());
    }

    /**
     * Обновляет профиль текущего пользователя; изменяются только переданные (не {@code null}) поля.
     * Эндпоинт: {@code PUT /api/user/profile}; доступен любому авторизованному пользователю.
     *
     * @param authentication текущий пользователь
     * @param request        новые значения полей профиля
     * @return обновлённые данные профиля
     */
    @PutMapping("/profile")
    public UserDto updateProfile(Authentication authentication, @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateUser(authentication.getName(), request);
    }

    /**
     * Загружает новый аватар, делает его аватаром пользователя и удаляет прежний файл аватара.
     * Эндпоинт: {@code POST /api/user/avatar} (multipart, поле {@code file});
     * доступен любому авторизованному пользователю. Допустимы только изображения.
     *
     * @param authentication текущий пользователь
     * @param file           загружаемое изображение
     * @return путь к сохранённому аватару
     * @throws com.dating.exception.BadRequestException если файл пустой или не является изображением
     */
    @PostMapping("/avatar")
    public UploadResponse uploadAvatar(Authentication authentication, @RequestParam("file") MultipartFile file) {
        FileDto uploaded = fileService.uploadAvatar(file, authentication.getName());
        return new UploadResponse(uploaded.filePath());
    }

    /**
     * Загружает один или несколько файлов (изображения или документы), переданных в поле формы
     * {@code file}. Все файлы проверяются до сохранения первого из них.
     * Эндпоинт: {@code POST /api/user/files} (multipart); доступен любому авторизованному пользователю.
     *
     * @param authentication текущий пользователь, которому будут принадлежать файлы
     * @param files          загружаемые файлы
     * @return описания сохранённых файлов
     * @throws com.dating.exception.BadRequestException если файл пустой или имеет недопустимый тип
     */
    @PostMapping("/files")
    public List<FileDto> uploadFiles(Authentication authentication, @RequestParam("file") List<MultipartFile> files) {
        return fileService.uploadFiles(files, authentication.getName());
    }

    /**
     * Возвращает список файлов, загруженных текущим пользователем.
     * Эндпоинт: {@code GET /api/user/files}; доступен любому авторизованному пользователю.
     *
     * @param authentication текущий пользователь
     * @return описания файлов пользователя
     */
    @GetMapping("/files")
    public List<FileDto> getFiles(Authentication authentication) {
        return fileService.getUserFiles(authentication.getName());
    }

    /**
     * Удаляет файл текущего пользователя; если это был его аватар, аватар сбрасывается.
     * Эндпоинт: {@code DELETE /api/user/files/{fileId}}; доступен любому авторизованному
     * пользователю, но только для собственных файлов.
     *
     * @param fileId         идентификатор файла
     * @param authentication текущий пользователь
     * @throws com.dating.exception.ForbiddenException если файл принадлежит другому пользователю
     */
    @DeleteMapping("/files/{fileId}")
    public void deleteFile(@PathVariable("fileId") Long fileId, Authentication authentication) {
        fileService.deleteFile(fileId, authentication.getName());
    }
}
