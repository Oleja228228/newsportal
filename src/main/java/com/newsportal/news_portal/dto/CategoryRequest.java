package com.newsportal.news_portal.dto;

import jakarta.validation.constraints.NotBlank;

public class CategoryRequest {
    @NotBlank
    private String name;


    public CategoryRequest(){}

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
