package com.dating.controller;

import com.dating.dto.FileDto;
import com.dating.dto.NewsDto;
import com.dating.dto.NewsRequest;
import com.dating.dto.UploadResponse;
import com.dating.security.ModeratorOrAdmin;
import com.dating.service.FileService;
import com.dating.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST-контроллер новостей (префикс {@code /api/news}).
 * Читать новости может любой посетитель, а создавать, изменять и удалять их, а также
 * загружать картинки — только модераторы и администраторы.
 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;
    private final FileService fileService;

    /**
     * Возвращает все новости, от новых к старым.
     * Эндпоинт: {@code GET /api/news}; доступен всем без авторизации.
     *
     * @return список новостей
     */
    @GetMapping
    public List<NewsDto> getAllNews() {
        return newsService.getAllNews();
    }

    /**
     * Возвращает новость по идентификатору.
     * Эндпоинт: {@code GET /api/news/{id}}; доступен всем без авторизации.
     *
     * @param id идентификатор новости
     * @return новость
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена (ответ 404)
     */
    @GetMapping("/{id}")
    public NewsDto getNewsById(@PathVariable("id") Long id) {
        return newsService.getNewsById(id);
    }

    /**
     * Создаёт новость; автором становится текущий пользователь.
     * Эндпоинт: {@code POST /api/news}; доступен модератору и администратору.
     *
     * @param request        заголовок и текст новости
     * @param authentication текущий пользователь, который станет автором
     * @return созданная новость
     */
    @PostMapping
    @ModeratorOrAdmin
    public NewsDto createNews(@Valid @RequestBody NewsRequest request, Authentication authentication) {
        return newsService.createNews(request, authentication.getName());
    }

    /**
     * Изменяет заголовок и текст существующей новости.
     * Эндпоинт: {@code PUT /api/news/{id}}; доступен модератору и администратору.
     *
     * @param id      идентификатор новости
     * @param request новые заголовок и текст
     * @return обновлённая новость
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена (ответ 404)
     */
    @PutMapping("/{id}")
    @ModeratorOrAdmin
    public NewsDto updateNews(@PathVariable("id") Long id, @Valid @RequestBody NewsRequest request) {
        return newsService.updateNews(id, request);
    }

    /**
     * Удаляет новость.
     * Эндпоинт: {@code DELETE /api/news/{id}}; доступен модератору и администратору.
     *
     * @param id идентификатор новости
     */
    @DeleteMapping("/{id}")
    @ModeratorOrAdmin
    public void deleteNews(@PathVariable("id") Long id) {
        newsService.deleteNews(id);
    }

    /**
     * Загружает картинку для новости и привязывает её к новости.
     * Эндпоинт: {@code POST /api/news/{id}/image} (multipart, поле {@code file});
     * доступен модератору и администратору. Допустимы только изображения.
     * Сначала проверяется существование новости, чтобы при ошибке 404 на диск ничего не попало.
     *
     * @param id             идентификатор новости
     * @param file           загружаемое изображение
     * @param authentication текущий пользователь, которому будет принадлежать файл
     * @return путь к сохранённому файлу
     * @throws com.dating.exception.ResourceNotFoundException если новость не найдена (ответ 404)
     * @throws com.dating.exception.BadRequestException       если файл пустой или не является изображением
     */
    @PostMapping("/{id}/image")
    @ModeratorOrAdmin
    public UploadResponse uploadNewsImage(@PathVariable("id") Long id,
                                          @RequestParam("file") MultipartFile file,
                                          Authentication authentication) {
        newsService.getNewsById(id); // 404 до того, как что-либо будет записано на диск
        FileDto uploaded = fileService.uploadImage(file, authentication.getName());
        newsService.setNewsImage(id, uploaded.filePath());
        return new UploadResponse(uploaded.filePath());
    }
}
