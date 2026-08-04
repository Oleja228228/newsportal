package com.newsportal.news_portal.repository;

import com.newsportal.news_portal.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {
}
