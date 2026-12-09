package com.dating.service;

import com.dating.entity.FileEntity;
import com.dating.entity.User;
import com.dating.repository.FileRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public FileEntity uploadFile(MultipartFile file, String username) throws IOException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + extension;

        // Save file
        Path filePath = uploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath);

        // Save to database
        FileEntity fileEntity = FileEntity.builder()
                .fileName(originalFilename)
                .filePath("/uploads/" + newFilename)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .user(user)
                .build();

        return fileRepository.save(fileEntity);
    }

    public List<FileEntity> getUserFiles(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        return fileRepository.findByUser(user);
    }

    public void deleteFile(Long fileId) {
        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("Файл не найден"));

        // Delete physical file
        try {
            Path filePath = Paths.get(file.getFilePath().replace("/uploads/", uploadDir + "/"));
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log error but continue
        }

        fileRepository.delete(file);
    }
}
