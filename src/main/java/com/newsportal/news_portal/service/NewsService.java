package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.Category;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.entity.NewsCategory;
import com.newsportal.news_portal.exception.NewsNotFoundException;
import com.newsportal.news_portal.repository.CategoryRepository;
import com.newsportal.news_portal.repository.NewsCategoryRepository;
import com.newsportal.news_portal.repository.NewsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NewsService {

    private final NewsRepository newsRepository;
    private final CategoryRepository categoryRepository;
    private final NewsCategoryRepository newsCategoryRepository;

    public NewsService(NewsRepository newsRepository, CategoryRepository categoryRepository, NewsCategoryRepository newsCategoryRepository){
        this.newsRepository = newsRepository;
        this.categoryRepository = categoryRepository;
        this.newsCategoryRepository =newsCategoryRepository;
    }

    public Page<News> getAllNews(Pageable pageable){
        return newsRepository.findAll(pageable);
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

    public News savedNewsWithCategories(News news, List<Long> categoryIds){
        News savedNews = saveNews(news);
        if(categoryIds != null) {
            for (Long categoryId : categoryIds) {
                Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                        new IllegalArgumentException());
                NewsCategory newsCategory = new NewsCategory();
                newsCategory.setNews(savedNews);
                newsCategory.setCategory(category);
                newsCategoryRepository.save(newsCategory);

            }
        }
        return savedNews;

    }


}
