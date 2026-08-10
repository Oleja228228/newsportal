package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.mapper.NewsMapper;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.service.NewsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/news")
public class NewsController {
    private final NewsMapper newsMapper;
    private final NewsService newsService;
    private final PageMapper pageMapper;

    public NewsController(NewsService newsService, NewsMapper newsMapper, PageMapper pageMapper){
        this.newsService = newsService;
        this.newsMapper = newsMapper;
        this.pageMapper = pageMapper;
    }

    @GetMapping
    public PageResponse<NewsResponse> getAllNews(@RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 10, sort = {"createdAt"}
            , direction = Sort.Direction.DESC) Pageable pageable){
        Page<News> newsPage;

        if(categoryId == null){
            newsPage = newsService.getAllNews(pageable);
        }else{
            newsPage = newsService.getNewsByCategory(categoryId, pageable);
        }

        Page<NewsResponse> responsePage = newsPage.map(newsMapper::toResponse);

        return pageMapper.toResponse(responsePage);
    }

    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable("id") Long id){
        return newsMapper.toResponse(newsService.getNewsById(id));
    }

    @PostMapping
    public ResponseEntity<NewsResponse> addNews(@Valid @RequestBody NewsRequest request) {
        News news = newsMapper.toEntity(request);
        News savedNews = newsService.savedNewsWithCategories(news, request.getCategoryIds());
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
    public ResponseEntity<NewsResponse> updateNews(@PathVariable("id") Long id
            ,@Valid @RequestBody NewsRequest request){
        News updateNews = newsService.updateNews(
                id,
                newsMapper.toEntity(request),
                request.getCategoryIds()
        );
        return ResponseEntity.ok(newsMapper.toResponse(updateNews));
    }
}
