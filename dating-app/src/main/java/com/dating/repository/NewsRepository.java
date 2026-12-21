package com.dating.repository;

import com.dating.entity.News;
import com.dating.entity.User;
import com.dating.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    /** Loads the authors in the same query instead of one extra query per news item. */
    @EntityGraph(attributePaths = "author")
    List<News> findAllByOrderByCreatedAtDesc();

    /** Keeps the news but detaches it from its author, so the author's account can be deleted. */
    @Modifying(flushAutomatically = true)
    @Query("update News n set n.author = null where n.author = :author")
    void clearAuthor(@Param("author") User author);

    /** Called when an uploaded file is deleted, so no news keeps pointing at a missing picture. */
    @Modifying(flushAutomatically = true)
    @Query("update News n set n.imagePath = null where n.imagePath = :path")
    void clearImagePath(@Param("path") String path);

    default News findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость не найдена"));
    }
}
