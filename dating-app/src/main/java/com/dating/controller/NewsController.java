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

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;
    private final FileService fileService;

    @GetMapping
    public List<NewsDto> getAllNews() {
        return newsService.getAllNews();
    }

    @GetMapping("/{id}")
    public NewsDto getNewsById(@PathVariable("id") Long id) {
        return newsService.getNewsById(id);
    }

    @PostMapping
    @ModeratorOrAdmin
    public NewsDto createNews(@Valid @RequestBody NewsRequest request, Authentication authentication) {
        return newsService.createNews(request, authentication.getName());
    }

    @PutMapping("/{id}")
    @ModeratorOrAdmin
    public NewsDto updateNews(@PathVariable("id") Long id, @Valid @RequestBody NewsRequest request) {
        return newsService.updateNews(id, request);
    }

    @DeleteMapping("/{id}")
    @ModeratorOrAdmin
    public void deleteNews(@PathVariable("id") Long id) {
        newsService.deleteNews(id);
    }

    @PostMapping("/{id}/image")
    @ModeratorOrAdmin
    public UploadResponse uploadNewsImage(@PathVariable("id") Long id,
                                          @RequestParam("file") MultipartFile file,
                                          Authentication authentication) {
        newsService.getNewsById(id); // 404 before anything is written to disk
        FileDto uploaded = fileService.uploadImage(file, authentication.getName());
        newsService.setNewsImage(id, uploaded.filePath());
        return new UploadResponse(uploaded.filePath());
    }
}
