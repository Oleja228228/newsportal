package com.newsportal.news_portal.mapper;

import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.entity.News;
import org.springframework.stereotype.Component;

@Component
public class NewsMapper {


    public NewsResponse toResponse(News news){
        if(news == null)
            throw new IllegalArgumentException();

        NewsResponse response = new NewsResponse();
        response.setContent(news.getContent());
        response.setTitle(news.getTitle());
        response.setId(news.getId());
        response.setCreatedAt(news.getCreatedAt());
        response.setUpdatedAt(news.getUpdatedAt());
        return response;
    }

    public News toEntity(NewsRequest request){
        if(request == null)
            throw new IllegalArgumentException();

        News news = new News();
        news.setContent(request.getContent());
        news.setTitle(request.getTitle());

        return news;
    }
}
