package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.Category;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.entity.NewsCategory;
import com.newsportal.news_portal.exception.CategoryNotFoundException;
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

    public Page<News> getNews(String search, Long categoryId, Pageable pageable){
        if(categoryId != null && categoryId <= 0)
            throw new IllegalArgumentException("Invalid id");

        boolean hasSearch = search != null && !search.isBlank();
        if (search != null)
            search = search.trim();

        if(!hasSearch && categoryId == null){
            return newsRepository.findAll(pageable);
        }else if(hasSearch && categoryId == null){
            return newsRepository.findAllByTitleContainingOrContentContaining(search, search, pageable);
        }else if(!hasSearch && categoryId != null){
            return newsRepository.findByNewsCategories_Category_Id(categoryId, pageable);
        }else{
            return newsRepository.findBySearchWithCategoryId(search, categoryId, pageable);
        }
    }


    public News getNewsById(Long id){
        if(id <= 0)
            throw new IllegalArgumentException("Invalid id");

        return  newsRepository.findById(id).orElseThrow(() ->
                new NewsNotFoundException("News not found"));
    }

    public News saveNews(News news){
        return newsRepository.save(news);
    }

    @Transactional
    public void deleteNewsById(Long id){
        getNewsById(id);
        newsCategoryRepository.deleteByNews_Id(id);
        newsRepository.deleteById(id);
    }

    @Transactional
    public News updateNews(Long id, News news, List<Long> categoriesId) {
        News oldNews = getNewsById(id);
        oldNews.setTitle(news.getTitle());
        oldNews.setContent(news.getContent());
        if (categoriesId == null) {
            return saveNews(oldNews);
        } else if (categoriesId.isEmpty()) {
            newsCategoryRepository.deleteByNews_Id(oldNews.getId());
        } else {
            newsCategoryRepository.deleteByNews_Id(oldNews.getId());
            for (Long categoryId : categoriesId) {
                Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));
                NewsCategory newsCategory = new NewsCategory();
                newsCategory.setNews(oldNews);
                newsCategory.setCategory(category);
                newsCategoryRepository.save(newsCategory);
            }
        }
        return saveNews(oldNews);
    }

    @Transactional
    public News savedNewsWithCategories(News news, List<Long> categoryIds){
        News savedNews = saveNews(news);
        if(categoryIds != null) {
            for (Long categoryId : categoryIds) {
                Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));
                NewsCategory newsCategory = new NewsCategory();
                newsCategory.setNews(savedNews);
                newsCategory.setCategory(category);
                newsCategoryRepository.save(newsCategory);

            }
        }
        return savedNews;

    }

}
