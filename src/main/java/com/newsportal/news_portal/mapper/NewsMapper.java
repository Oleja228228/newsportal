package com.newsportal.news_portal.mapper;

import com.newsportal.news_portal.dto.CategoryResponse;
import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.entity.NewsCategory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class NewsMapper {
    private final CategoryMapper categoryMapper;
    public final UserMapper userMapper;

    public NewsMapper(CategoryMapper categoryMapper, UserMapper userMapper){
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
    }

    public NewsResponse toResponse(News news){
        if(news == null)
            throw new IllegalArgumentException();

        NewsResponse response = new NewsResponse();
        response.setContent(news.getContent());
        response.setTitle(news.getTitle());
        response.setId(news.getId());
        response.setCreatedAt(news.getCreatedAt());
        response.setUpdatedAt(news.getUpdatedAt());
        response.setCategoryResponses(getCategoriesWithNews(news));
        response.setAuthor(userMapper.toResponse(news.getAuthor()));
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

    public List<CategoryResponse> getCategoriesWithNews(News news){
        List<NewsCategory> categories =  news.getNewsCategories();

        List<CategoryResponse> responses = new ArrayList<>();
        for(NewsCategory newsCategory : categories){
            responses.add(categoryMapper.toResponse(newsCategory.getCategory()));

        }
        return responses;

    }
}
