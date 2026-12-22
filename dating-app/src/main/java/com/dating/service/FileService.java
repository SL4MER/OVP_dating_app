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
 * Сервис файлов: хранит загруженные файлы на диске, а их метаданные — в базе данных.
 *
 * Принимается только список разрешённых расширений. Всё, что браузер мог бы выполнить,
 * будучи отданным с нашего же origin (html, svg, js и т. п.), отклоняется,
 * потому что загруженные файлы общедоступны.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    /** URL-префикс, по которому отдаются загруженные файлы (см. WebConfig). */
    public static final String UPLOAD_URL_PREFIX = "/uploads/";

    /** Разрешённые расширения изображений. */
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    /** Разрешённые расширения документов. */
    private static final Set<String> DOCUMENT_EXTENSIONS =
            Set.of("pdf", "txt", "doc", "docx", "xls", "xlsx", "odt", "ods");
    /** Безопасное расширение: только строчные латинские буквы и цифры, длиной от 1 до 10 символов. */
    /** Максимальное число файлов, которое может хранить один пользователь (защита от забивания диска). */
    private static final int MAX_FILES_PER_USER = 100;

    private static final Pattern SAFE_EXTENSION = Pattern.compile("[a-z0-9]{1,10}");

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final NewsRepository newsRepository;

    /** Каталог на диске, в котором хранятся загруженные файлы (настройка {@code app.upload.dir}). */
    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Загружает один или несколько файлов (изображения или документы).
     * Сначала проверяются все файлы, и только потом начинается сохранение, поэтому
     * при ошибке в одном из файлов не сохраняется ни один.
     *
     * @param files    загружаемые файлы
     * @param username имя пользователя — владельца файлов
     * @return описания сохранённых файлов
     * @throws BadRequestException  если файл пустой, имеет недопустимый тип или не является изображением,
     *                              а также если у пользователя было бы больше {@value #MAX_FILES_PER_USER} файлов
     * @throws FileStorageException если не удалось записать файл на диск
     */
    @Transactional
    public List<FileDto> uploadFiles(List<MultipartFile> files, String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        files.forEach(file -> validate(file, false));
        if (fileRepository.countByUser(user) + files.size() > MAX_FILES_PER_USER) {
            throw new BadRequestException("Достигнут лимит файлов: не более " + MAX_FILES_PER_USER + " на пользователя");
        }
        return files.stream()
                .map(file -> FileDto.from(store(file, user, false)))
                .toList();
    }

    /**
     * Загружает одно изображение (используется для картинок новостей).
     *
     * @param file     файл изображения
     * @param username имя пользователя — владельца файла
     * @return описание сохранённого файла
     * @throws BadRequestException  если файл пустой или не является допустимым изображением
     * @throws FileStorageException если не удалось записать файл на диск
     */
    @Transactional
    public FileDto uploadImage(MultipartFile file, String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        return FileDto.from(store(file, user, true));
    }

    /**
     * Сохраняет новый аватар, делает его аватаром пользователя и удаляет файл предыдущего аватара.
     *
     * @param file     файл изображения
     * @param username имя пользователя
     * @return описание сохранённого файла
     * @throws BadRequestException  если файл пустой или не является допустимым изображением
     * @throws FileStorageException если не удалось записать файл на диск
     */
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

    /**
     * Возвращает список файлов, загруженных пользователем.
     *
     * @param username имя пользователя
     * @return описания файлов пользователя
     */
    @Transactional(readOnly = true)
    public List<FileDto> getUserFiles(String username) {
        User user = userRepository.findByUsernameOrThrow(username);
        return fileRepository.findByUser(user).stream()
                .map(FileDto::from)
                .toList();
    }

    /**
     * Удаляет файл. Это может сделать только его владелец. Если файл был аватаром владельца,
     * аватар сбрасывается; новости, использовавшие файл как картинку, остаются без картинки.
     *
     * @param fileId   идентификатор файла
     * @param username имя пользователя, выполняющего удаление
     * @throws com.dating.exception.ResourceNotFoundException если файл не найден
     * @throws ForbiddenException                              если файл чужой или у него нет владельца
     */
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

    /**
     * Удаляет все файлы пользователя (с диска и из базы данных). Вызывается при удалении аккаунта.
     *
     * @param user владелец файлов
     */
    @Transactional
    public void deleteAllFilesOf(User user) {
        List<FileEntity> files = fileRepository.findByUser(user);
        files.forEach(file -> {
            newsRepository.clearImagePath(file.getFilePath());
            deleteFromDisk(file);
        });
        fileRepository.deleteAll(files);
    }

    // ------------------------------------------------------------------ внутренние методы

    /**
     * Проверяет файл, записывает его на диск под случайным именем и сохраняет запись о нём в базе данных.
     *
     * @param file      загружаемый файл
     * @param user      владелец файла
     * @param imageOnly {@code true}, если допустимы только изображения
     * @return сохранённая сущность файла
     * @throws BadRequestException  если файл не прошёл проверку
     * @throws FileStorageException если не удалось записать файл на диск
     */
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

    /**
     * Проверяет файл и возвращает его расширение в нижнем регистре.
     * Файл должен быть непустым и иметь расширение из списка разрешённых; для изображений
     * дополнительно проверяется, что заявленный Content-Type начинается с {@code image/}.
     *
     * @param file      проверяемый файл
     * @param imageOnly {@code true}, если допустимы только изображения
     * @return проверенное расширение в нижнем регистре
     * @throws BadRequestException если файл не прошёл проверку
     */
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

    /**
     * Копирует содержимое файла в каталог загрузок под указанным именем,
     * при необходимости создавая каталог.
     *
     * @param file       загружаемый файл
     * @param storedName имя, под которым файл сохраняется на диске
     * @throws FileStorageException при ошибке ввода-вывода
     */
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

    /**
     * Полностью удаляет файл: сбрасывает ссылки на него в новостях, удаляет его с диска
     * и удаляет запись из базы данных.
     *
     * @param file удаляемый файл
     */
    private void removeFile(FileEntity file) {
        newsRepository.clearImagePath(file.getFilePath());
        deleteFromDisk(file);
        fileRepository.delete(file);
    }

    /**
     * Удаляет файл с диска. Ошибка удаления только логируется: запись в базе данных
     * всё равно будет удалена, а оставшийся «осиротевший» файл не стоит срыва запроса.
     *
     * @param file файл, чьё содержимое нужно удалить с диска
     */
    private void deleteFromDisk(FileEntity file) {
        Path storedName = Paths.get(file.getFilePath()).getFileName();
        try {
            Files.deleteIfExists(Paths.get(uploadDir).resolve(storedName));
        } catch (IOException e) {
            // Запись в базе данных всё равно удаляется; из-за осиротевшего файла не стоит ронять запрос.
            log.warn("Не удалось удалить файл {} с диска", file.getFilePath(), e);
        }
    }

    /**
     * Выделяет расширение имени файла.
     *
     * @param filename исходное имя файла (может быть {@code null})
     * @return расширение в нижнем регистре без точки либо пустая строка,
     *         если его нет или оно выглядит небезопасным
     */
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
