package com.newsportal.news_portal.mapper;

import com.newsportal.news_portal.dto.CategoryRequest;
import com.newsportal.news_portal.dto.CategoryResponse;
import com.newsportal.news_portal.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category){
        if(category == null)
          throw new IllegalArgumentException();

        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        return response;
    }

    public Category toEntity(CategoryRequest request){
        if(request == null)
            throw new IllegalArgumentException();

        Category category = new Category();
        category.setName(request.getName());

        return category;
    }

}
