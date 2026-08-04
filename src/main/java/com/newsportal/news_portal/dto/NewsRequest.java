package com.newsportal.news_portal.dto;

import jakarta.validation.constraints.NotBlank;

public class NewsRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String content;

    public NewsRequest(){}

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getContent(){
        return content;
    }

    public void setContent(String content){
        this.content = content;
    }

}
