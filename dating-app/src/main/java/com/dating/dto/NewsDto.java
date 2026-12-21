package com.dating.dto;

import com.dating.entity.News;
import com.dating.entity.User;

import java.time.LocalDateTime;

/** Public representation of a news item. Exposes only the safe parts of the author. */
public record NewsDto(
        Long id,
        String title,
        String content,
        String imagePath,
        Author author,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public record Author(String firstName, String lastName) {

        static Author from(User user) {
            return new Author(user.getFirstName(), user.getLastName());
        }
    }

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
