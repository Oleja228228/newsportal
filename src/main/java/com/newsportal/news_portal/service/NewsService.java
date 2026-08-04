package com.newsportal.news_portal.service;

import com.newsportal.news_portal.repository.NewsRepository;
import org.springframework.stereotype.Service;

@Service
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository){
        this.newsRepository = newsRepository;
    }
}
