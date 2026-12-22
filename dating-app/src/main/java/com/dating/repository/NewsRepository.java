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

/** Репозиторий новостей ({@link News}). */
@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    /**
     * Возвращает все новости от новых к старым. Авторы загружаются тем же запросом,
     * а не отдельным запросом на каждую новость.
     *
     * @return новости, отсортированные по дате создания по убыванию
     */
    @EntityGraph(attributePaths = "author")
    List<News> findAllByOrderByCreatedAtDesc();

    /**
     * Оставляет новости пользователя, но убирает у них автора, чтобы аккаунт автора можно было удалить.
     *
     * @param author автор, у чьих новостей нужно сбросить ссылку на автора
     */
    @Modifying(flushAutomatically = true)
    @Query("update News n set n.author = null where n.author = :author")
    void clearAuthor(@Param("author") User author);

    /**
     * Вызывается при удалении загруженного файла, чтобы ни одна новость не ссылалась
     * на несуществующую картинку: у всех новостей с этим путём картинка сбрасывается.
     *
     * @param path URL-путь удаляемого файла
     */
    @Modifying(flushAutomatically = true)
    @Query("update News n set n.imagePath = null where n.imagePath = :path")
    void clearImagePath(@Param("path") String path);

    /**
     * Находит новость по идентификатору либо выбрасывает исключение.
     *
     * @param id идентификатор новости
     * @return найденная новость
     * @throws ResourceNotFoundException если новость не найдена
     */
    default News findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость не найдена"));
    }
}
