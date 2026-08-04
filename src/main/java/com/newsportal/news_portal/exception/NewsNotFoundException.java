package com.newsportal.news_portal.exception;

public class NewsNotFoundException extends RuntimeException{
    public NewsNotFoundException(String message){
        super(message);
    }
}
