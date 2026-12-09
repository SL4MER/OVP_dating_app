package com.dating.service;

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

    public List<News> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc();
    }

    public News getNewsById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Новость не найдена"));
    }

    @Transactional
    public News createNews(NewsRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        News news = News.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(author)
                .build();

        return newsRepository.save(news);
    }

    @Transactional
    public News updateNews(Long id, NewsRequest request) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Новость не найдена"));

        news.setTitle(request.getTitle());
        news.setContent(request.getContent());

        return newsRepository.save(news);
    }

    @Transactional
    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }

    public void setNewsImage(Long newsId, String imagePath) {
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new RuntimeException("Новость не найдена"));
        news.setImagePath(imagePath);
        newsRepository.save(news);
    }
}
