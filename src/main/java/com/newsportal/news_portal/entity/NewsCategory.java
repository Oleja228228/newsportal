package com.newsportal.news_portal.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "news_category")
public class NewsCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "news_id", nullable = false)
    private News news;
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public NewsCategory(){}

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public News getNews() {
        return news;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setNews(News news) {
        this.news = news;
    }
}
