package com.dating.service;

import com.dating.dto.NewsDto;
import com.dating.dto.NewsRequest;
import com.dating.entity.News;
import com.dating.entity.User;
import com.dating.repository.NewsRepository;
import com.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис новостей: чтение, создание, редактирование и удаление новостей.
 * Проверка прав (кто может менять новости) выполняется на уровне безопасности, а не здесь.
 */
@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    /**
     * Возвращает все новости, от самых свежих к самым старым.
     *
     * @return список новостей, отсортированный по дате создания по убыванию
     */
    @Transactional(readOnly = true)
    public List<NewsDto> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(NewsDto::from)
                .toList();
    }

    /**
     * Возвращает одну новость по идентификатору.
     *
     * @param id идентификатор новости
     * @return данные новости
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена
     */
    @Transactional(readOnly = true)
    public NewsDto getNewsById(Long id) {
        return NewsDto.from(newsRepository.findByIdOrThrow(id));
    }

    /**
     * Создаёт новость; автором становится указанный пользователь.
     *
     * @param request  заголовок и текст новости
     * @param username имя пользователя-автора
     * @return данные созданной новости
     * @throws com.dating.exception.ResourceNotFoundException если пользователь не найден
     */
    @Transactional
    public NewsDto createNews(NewsRequest request, String username) {
        User author = userRepository.findByUsernameOrThrow(username);

        News news = newsRepository.save(News.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(author)
                .build());
        return NewsDto.from(news);
    }

    /**
     * Изменяет заголовок и текст новости. Автор и картинка не меняются.
     *
     * @param id      идентификатор новости
     * @param request новые заголовок и текст
     * @return обновлённые данные новости
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена
     */
    @Transactional
    public NewsDto updateNews(Long id, NewsRequest request) {
        News news = newsRepository.findByIdOrThrow(id);
        news.setTitle(request.getTitle());
        news.setContent(request.getContent());

        // Сбрасываем изменения в БД, чтобы обработчик @PreUpdate обновил updatedAt до построения DTO.
        return NewsDto.from(newsRepository.saveAndFlush(news));
    }

    /**
     * Удаляет новость по идентификатору. Наличие новости предварительно не проверяется:
     * для несуществующего идентификатора {@code deleteById} в Spring Data JPA ничего не делает.
     *
     * @param id идентификатор новости
     */
    @Transactional
    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }

    /**
     * Привязывает к новости картинку (путь к ранее загруженному файлу).
     *
     * @param newsId    идентификатор новости
     * @param imagePath URL-путь к файлу картинки
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена
     */
    @Transactional
    public void setNewsImage(Long newsId, String imagePath) {
        newsRepository.findByIdOrThrow(newsId).setImagePath(imagePath);
    }
}
