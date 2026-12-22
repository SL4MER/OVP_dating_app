package com.dating.repository;

import com.dating.entity.FileEntity;
import com.dating.entity.User;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Репозиторий метаданных загруженных файлов ({@link FileEntity}). */
@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {

    /**
     * Находит все файлы указанного пользователя.
     *
     * @param user владелец файлов
     * @return список файлов (пустой, если файлов нет)
     */
    List<FileEntity> findByUser(User user);

    /**
     * Считает файлы указанного пользователя.
     *
     * @param user владелец файлов
     * @return количество файлов пользователя
     */
    long countByUser(User user);

    /**
     * Находит файл по его URL-пути (например, {@code /uploads/<uuid>.png}).
     *
     * @param filePath путь к файлу
     * @return файл или пустой {@link Optional}, если такого нет
     */
    Optional<FileEntity> findByFilePath(String filePath);

    /**
     * Находит файл по идентификатору либо выбрасывает исключение.
     *
     * @param id идентификатор файла
     * @return найденный файл
     * @throws ResourceNotFoundException если файл не найден
     */
    default FileEntity findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Файл не найден"));
    }
}
