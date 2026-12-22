package com.dating.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/** Новость, опубликованная пользователем (таблица {@code news}). */
@Entity
@Table(name = "news")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class News {

    /** Уникальный идентификатор новости. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Заголовок новости. */
    @Column(nullable = false, length = 255)
    private String title;

    /** Текст новости. */
    @Column(columnDefinition = "TEXT")
    private String content;

    /** URL-путь к картинке новости (загруженному файлу); может отсутствовать. */
    @Column(length = 500)
    private String imagePath;

    /**
     * Автор новости. Связь многие-к-одному (владелец связи — новость, столбец {@code author_id}),
     * загружается лениво. Каскадных операций нет; при удалении автора поле обнуляется.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    /**
     * Даты создания ({@code createdAt}, задаётся при первом сохранении)
     * и последнего изменения ({@code updatedAt}, обновляется при каждом изменении).
     */
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Перед первым сохранением выставляет время создания и последнего изменения. */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /** Перед обновлением записи обновляет время последнего изменения. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
