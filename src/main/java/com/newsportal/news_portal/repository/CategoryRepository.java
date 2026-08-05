package com.newsportal.news_portal.repository;

import com.newsportal.news_portal.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
