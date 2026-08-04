package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.exception.NewsNotFoundException;
import com.newsportal.news_portal.repository.NewsRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository){
        this.newsRepository = newsRepository;
    }

    public List<News> getAllNews(){
        return newsRepository.findAll();
    }

    public News getNewsById(Long id){
        if(id <= 0)
            throw new IllegalArgumentException();

        return  newsRepository.findById(id).orElseThrow(() ->
                new NewsNotFoundException("News not found"));
    }

    public News saveNews(News news){
        return newsRepository.save(news);
    }

    public void deleteNewsById(Long id){
        if(id <= 0)
            throw new IllegalArgumentException();
        getNewsById(id);
        newsRepository.deleteById(id);
    }

    public News updateNews(Long id, News news){
        if(id <= 0)
            throw new IllegalArgumentException();

        News oldNews = getNewsById(id);
        oldNews.setTitle(news.getTitle());
        oldNews.setContent(news.getContent());
        return saveNews(oldNews);
    }


}
