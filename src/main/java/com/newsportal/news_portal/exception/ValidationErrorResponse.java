package com.newsportal.news_portal.exception;


import java.util.HashMap;
import java.util.Map;

public class ValidationErrorResponse {

    private Map<String, String> errors;

    public ValidationErrorResponse(Map<String, String> errors){
        this.errors = errors;

    }

    public Map<String, String> getErrors(){
        return new HashMap<>(errors);
    }


}
