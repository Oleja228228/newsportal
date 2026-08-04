package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.service.NewsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService){
        this.newsService = newsService;
    }

    @GetMapping
    public List<News> getAllNews(){
        return newsService.getAllNews();
    }

    @GetMapping("/{id}")
    public News getNewsById(@PathVariable("id") Long id){
        return newsService.getNewsById(id);
    }

    @PostMapping
    public ResponseEntity<News> addNews(@Valid @RequestBody News news) {
        News savedNews = newsService.saveNews(news);
        URI location = URI.create("/news/" + savedNews.getId());

        return ResponseEntity.created(location).body(savedNews);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNewsById(@PathVariable("id") Long id){
        newsService.deleteNewsById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<News> updateNews(@PathVariable("id") Long id,@Valid @RequestBody News news){
        News updateNews = newsService.updateNews(id, news);
        return ResponseEntity.ok(updateNews);
    }
}
