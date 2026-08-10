package com.newsportal.news_portal.repository;

import com.newsportal.news_portal.entity.NewsCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsCategoryRepository extends JpaRepository<NewsCategory, Long> {

    public void deleteByCategory_Id(Long categoryId);
    public void deleteByNews_Id(Long id);
}
