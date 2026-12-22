package com.dating.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** Метаданные загруженного пользователем файла (таблица {@code files}); сам файл хранится на диске. */
@Entity
@Table(name = "files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileEntity {

    /** Уникальный идентификатор записи о файле. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Исходное имя файла, под которым его загрузил пользователь. */
    @Column(nullable = false, length = 255)
    private String fileName;

    /** URL-путь, по которому файл доступен (например, {@code /uploads/<uuid>.png}). */
    @Column(nullable = false, length = 500)
    private String filePath;

    /** MIME-тип файла, переданный клиентом. */
    @Column(length = 100)
    private String fileType;

    /** Размер файла в байтах. */
    private Long fileSize;

    /**
     * Владелец файла. Связь многие-к-одному (владелец связи — файл, столбец {@code user_id}),
     * загружается лениво. Каскадных операций нет: файлы пользователя удаляются явно при удалении аккаунта.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Дата и время загрузки; задаётся автоматически при первом сохранении. */
    private LocalDateTime uploadedAt;

    /** Перед первым сохранением выставляет время загрузки. */
    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
