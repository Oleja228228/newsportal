package com.newsportal.news_portal.repository;

import com.newsportal.news_portal.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {

    Page<News> findByNewsCategories_Category_Id(Long categoriesId, Pageable pageable);

    Page<News> findAllByTitleContainingOrContentContaining(String title, String content, Pageable pageable);

    @Query("""
        SELECT DISTINCT n
        FROM News n 
        JOIN n.newsCategories nc
        WHERE (n.title LIKE %:search%
        OR n.content LIKE %:search%)
        AND nc.category.id = :categoryId
""")
    Page<News> findBySearchWithCategoryId(@Param("search") String search,@Param("categoryId") Long categoryId, Pageable pageable);
}
