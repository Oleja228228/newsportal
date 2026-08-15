package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.*;
import com.newsportal.news_portal.exception.CategoryNotFoundException;
import com.newsportal.news_portal.exception.NewsNotFoundException;
import com.newsportal.news_portal.repository.CategoryRepository;
import com.newsportal.news_portal.repository.NewsCategoryRepository;
import com.newsportal.news_portal.repository.NewsRepository;
import com.newsportal.news_portal.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NewsService {

    private final NewsRepository newsRepository;
    private final CategoryRepository categoryRepository;
    private final NewsCategoryRepository newsCategoryRepository;
    private final UserRepository userRepository;

    public NewsService(NewsRepository newsRepository,
                       CategoryRepository categoryRepository,
                       NewsCategoryRepository newsCategoryRepository,
                       UserRepository userRepository){
        this.newsRepository = newsRepository;
        this.categoryRepository = categoryRepository;
        this.newsCategoryRepository =newsCategoryRepository;
        this.userRepository = userRepository;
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
        News news = getNewsById(id);
        if(!canEditNews(news))
            throw new AccessDeniedException("You don't have permission to modify this news");
        newsCategoryRepository.deleteByNews_Id(id);
        newsRepository.deleteById(id);
    }

    @Transactional
    public News updateNews(Long id, News news, List<Long> categoriesId) {
        News oldNews = getNewsById(id);
        if(!canEditNews(oldNews))
            throw new AccessDeniedException("You don't have permission to modify this news");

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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() ->
                new IllegalArgumentException());

        news.setAuthor(user);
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


    private boolean canEditNews(News news){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() ->
                new IllegalArgumentException());

        if(user.getRole().equals(Role.ADMIN)){
            return true;
        }else if(news.getAuthor().getId().equals(user.getId())){
            return true;
        }
        return false;
    }

}
