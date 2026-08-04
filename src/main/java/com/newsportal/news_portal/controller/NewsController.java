package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.mapper.NewsMapper;
import com.newsportal.news_portal.service.NewsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/news")
public class NewsController {
    private final NewsMapper newsMapper;
    private final NewsService newsService;

    public NewsController(NewsService newsService, NewsMapper newsMapper){
        this.newsService = newsService;
        this.newsMapper = newsMapper;
    }

    @GetMapping
    public List<NewsResponse> getAllNews(){
        return newsService.getAllNews().stream().map(x -> newsMapper.toResponse(x)).toList();
    }

    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable("id") Long id){
        return newsMapper.toResponse(newsService.getNewsById(id));
    }

    @PostMapping
    public ResponseEntity<NewsResponse> addNews(@Valid @RequestBody NewsRequest request) {
        News news = newsMapper.toEntity(request);
        News savedNews = newsService.saveNews(news);
        NewsResponse response = newsMapper.toResponse(savedNews);
        URI location = URI.create("/news/" + savedNews.getId());

        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNewsById(@PathVariable("id") Long id){
        newsService.deleteNewsById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<NewsResponse> updateNews(@PathVariable("id") Long id,@Valid @RequestBody NewsRequest request){
        News updateNews = newsService.updateNews(
                id,
                newsMapper.toEntity(request)
        );
        return ResponseEntity.ok(newsMapper.toResponse(updateNews));
    }
}
