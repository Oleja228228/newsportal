package com.newsportal.news_portal.repository;

import com.newsportal.news_portal.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {

    public Page<News> findByNewsCategories_Category_Id(Long categoriesId, Pageable pageable);
}
