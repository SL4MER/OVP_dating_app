package com.dating.controller;

import com.dating.dto.NewsRequest;
import com.dating.entity.FileEntity;
import com.dating.entity.News;
import com.dating.service.FileService;
import com.dating.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;
    private final FileService fileService;

    @GetMapping
    public ResponseEntity<List<News>> getAllNews() {
        return ResponseEntity.ok(newsService.getAllNews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<News> getNewsById(@PathVariable Long id) {
        return ResponseEntity.ok(newsService.getNewsById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<News> createNews(@Valid @RequestBody NewsRequest request,
                                            Authentication authentication) {
        return ResponseEntity.ok(newsService.createNews(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<News> updateNews(@PathVariable Long id,
                                            @Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(newsService.updateNews(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/image")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<Map<String, String>> uploadNewsImage(@PathVariable Long id,
                                                                @RequestParam("file") MultipartFile file,
                                                                Authentication authentication) throws IOException {
        FileEntity fileEntity = fileService.uploadFile(file, authentication.getName());
        newsService.setNewsImage(id, fileEntity.getFilePath());
        return ResponseEntity.ok(Map.of("path", fileEntity.getFilePath()));
    }
}
