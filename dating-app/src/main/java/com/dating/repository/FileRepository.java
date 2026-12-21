package com.dating.repository;

import com.dating.entity.FileEntity;
import com.dating.entity.User;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findByUser(User user);

    Optional<FileEntity> findByFilePath(String filePath);

    default FileEntity findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Файл не найден"));
    }
}
