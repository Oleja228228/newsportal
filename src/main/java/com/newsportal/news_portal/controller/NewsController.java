package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.service.NewsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
