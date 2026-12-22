package com.dating.dto;

import com.dating.entity.News;
import com.dating.entity.User;

import java.time.LocalDateTime;

/**
 * Публичное представление новости. Об авторе раскрываются только безопасные данные.
 *
 * @param id        идентификатор новости
 * @param title     заголовок
 * @param content   текст новости
 * @param imagePath путь к картинке новости или {@code null}, если картинки нет
 * @param author    автор или {@code null}, если автор неизвестен
 * @param createdAt время создания
 * @param updatedAt время последнего изменения
 */
public record NewsDto(
        Long id,
        String title,
        String content,
        String imagePath,
        Author author,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    /**
     * Безопасные данные автора новости: только имя и фамилия.
     *
     * @param firstName имя автора
     * @param lastName  фамилия автора
     */
    public record Author(String firstName, String lastName) {

        /**
         * Создаёт данные автора по пользователю.
         *
         * @param user автор новости
         * @return имя и фамилия автора
         */
        static Author from(User user) {
            return new Author(user.getFirstName(), user.getLastName());
        }
    }

    /**
     * Создаёт DTO по сущности новости. Если у новости нет автора (например, его аккаунт удалён),
     * поле {@code author} будет {@code null}.
     *
     * @param news сущность новости
     * @return публичное представление новости
     */
    public static NewsDto from(News news) {
        User author = news.getAuthor();
        return new NewsDto(
                news.getId(),
                news.getTitle(),
                news.getContent(),
                news.getImagePath(),
                author == null ? null : Author.from(author),
                news.getCreatedAt(),
                news.getUpdatedAt());
    }
}
