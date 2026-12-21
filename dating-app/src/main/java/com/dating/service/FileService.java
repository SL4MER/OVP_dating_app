package com.dating.service;

import com.dating.dto.FileDto;
import com.dating.entity.FileEntity;
import com.dating.entity.User;
import com.dating.exception.BadRequestException;
import com.dating.exception.FileStorageException;
import com.dating.exception.ForbiddenException;
import com.dating.repository.FileRepository;
import com.dating.repository.NewsRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Stores uploaded files on disk and their metadata in the database.
 *
 * Only an allowlist of extensions is accepted. Anything that a browser could execute when it is
 * served from our own origin (html, svg, js, ...) is rejected, because uploads are public.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    /** URL prefix under which uploaded files are served (see WebConfig). */
    public static final String UPLOAD_URL_PREFIX = "/uploads/";

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final Set<String> DOCUMENT_EXTENSIONS =
            Set.of("pdf", "txt", "doc", "docx", "xls", "xlsx", "odt", "ods");
    private static final Pattern SAFE_EXTENSION = Pattern.compile("[a-z0-9]{1,10}");

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final NewsRepository newsRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    /** Uploads one or more files (images or documents). All files are validated before any is stored. */
    @Transactional
    public List<FileDto> uploadFiles(List<MultipartFile> files, String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        files.forEach(file -> validate(file, false));
        return files.stream()
                .map(file -> FileDto.from(store(file, user, false)))
                .toList();
    }

    /** Uploads a single image (used for news pictures). */
    @Transactional
    public FileDto uploadImage(MultipartFile file, String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        return FileDto.from(store(file, user, true));
    }

    /** Stores a new avatar, makes it the user's avatar and removes the previous avatar file. */
    @Transactional
    public FileDto uploadAvatar(MultipartFile file, String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        String previousAvatar = user.getAvatarPath();

        FileEntity saved = store(file, user, true);
        user.setAvatarPath(saved.getFilePath());

        if (previousAvatar != null) {
            fileRepository.findByFilePath(previousAvatar).ifPresent(this::removeFile);
        }
        return FileDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<FileDto> getUserFiles(String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        return fileRepository.findByUser(user).stream()
                .map(FileDto::from)
                .toList();
    }

    /** Deletes a file. Only its owner may do that. If it was the owner's avatar, the avatar is cleared. */
    @Transactional
    public void deleteFile(Long fileId, String username) {
        FileEntity file = fileRepository.findByIdOrThrow(fileId);
        User owner = file.getUser();
        if (owner == null || !owner.getUsername().equals(username)) {
            throw new ForbiddenException("Нельзя удалить чужой файл");
        }
        if (file.getFilePath().equals(owner.getAvatarPath())) {
            owner.setAvatarPath(null);
        }
        removeFile(file);
    }

    /** Removes every file of a user (disk and database). Used when the account is deleted. */
    @Transactional
    public void deleteAllFilesOf(User user) {
        List<FileEntity> files = fileRepository.findByUser(user);
        files.forEach(file -> {
            newsRepository.clearImagePath(file.getFilePath());
            deleteFromDisk(file);
        });
        fileRepository.deleteAll(files);
    }

    // ------------------------------------------------------------------ internals

    private FileEntity store(MultipartFile file, User user, boolean imageOnly) {
        String extension = validate(file, imageOnly);
        String storedName = UUID.randomUUID() + "." + extension;
        writeToDisk(file, storedName);

        return fileRepository.save(FileEntity.builder()
                .fileName(file.getOriginalFilename())
                .filePath(UPLOAD_URL_PREFIX + storedName)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .user(user)
                .build());
    }

    /** Returns the validated, lower-case extension or throws {@link BadRequestException}. */
    private static String validate(MultipartFile file, boolean imageOnly) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Файл пустой");
        }

        String extension = extensionOf(file.getOriginalFilename());
        boolean isImage = IMAGE_EXTENSIONS.contains(extension);

        if (imageOnly && !isImage) {
            throw new BadRequestException("Допустимы только изображения: jpg, png, gif, webp");
        }
        if (!isImage && !DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Недопустимый тип файла. Разрешены изображения и документы (pdf, txt, doc, docx, xls, xlsx, odt, ods)");
        }

        String contentType = file.getContentType();
        if (isImage && (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/"))) {
            throw new BadRequestException("Файл не является изображением");
        }
        return extension;
    }

    private void writeToDisk(MultipartFile file, String storedName) {
        Path directory = Paths.get(uploadDir);
        try {
            Files.createDirectories(directory);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, directory.resolve(storedName));
            }
        } catch (IOException e) {
            throw new FileStorageException("Не удалось сохранить файл", e);
        }
    }

    private void removeFile(FileEntity file) {
        newsRepository.clearImagePath(file.getFilePath());
        deleteFromDisk(file);
        fileRepository.delete(file);
    }

    private void deleteFromDisk(FileEntity file) {
        Path storedName = Paths.get(file.getFilePath()).getFileName();
        try {
            Files.deleteIfExists(Paths.get(uploadDir).resolve(storedName));
        } catch (IOException e) {
            // The database record is still removed; an orphaned file is not worth failing the request.
            log.warn("Не удалось удалить файл {} с диска", file.getFilePath(), e);
        }
    }

    /** Lower-case extension without the dot, or an empty string if there is none or it looks unsafe. */
    private static String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        String extension = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        return SAFE_EXTENSION.matcher(extension).matches() ? extension : "";
    }
}
