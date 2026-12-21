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

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<NewsDto> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(NewsDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NewsDto getNewsById(Long id) {
        return NewsDto.from(newsRepository.findByIdOrThrow(id));
    }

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

    @Transactional
    public NewsDto updateNews(Long id, NewsRequest request) {
        News news = newsRepository.findByIdOrThrow(id);
        news.setTitle(request.getTitle());
        news.setContent(request.getContent());

        // Flush so the @PreUpdate hook refreshes updatedAt before the DTO is built.
        return NewsDto.from(newsRepository.saveAndFlush(news));
    }

    @Transactional
    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }

    @Transactional
    public void setNewsImage(Long newsId, String imagePath) {
        newsRepository.findByIdOrThrow(newsId).setImagePath(imagePath);
    }
}
