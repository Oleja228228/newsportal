package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.Category;
import com.newsportal.news_portal.exception.CategoryNotFoundException;
import com.newsportal.news_portal.repository.CategoryRepository;
import com.newsportal.news_portal.repository.NewsCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final NewsCategoryRepository newsCategoryRepository;

    public CategoryService(CategoryRepository categoryRepository
    , NewsCategoryRepository newsCategoryRepository){
        this.categoryRepository =categoryRepository;
        this.newsCategoryRepository =newsCategoryRepository;
    }

    public Page<Category> getAllCategories(Pageable pageable){
        return categoryRepository.findAll(pageable);
    }

    public Category getCategoryById(Long id){
        if(id <= 0)
            throw new IllegalArgumentException("Invalid id");

        return categoryRepository.findById(id).orElseThrow(() ->
                new CategoryNotFoundException("Category is not found"));
    }

    public Category saveCategory(Category category){
        if(category == null)
            throw new IllegalArgumentException();

        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategoryById(Long id){
        getCategoryById(id);
        newsCategoryRepository.deleteByCategory_Id(id);
        categoryRepository.deleteById(id);
    }

    public Category updateCategory(Long id, Category category){
        if(category == null)
            throw new IllegalArgumentException();

        Category oldCategory = getCategoryById(id);
        oldCategory.setName(category.getName());
        return saveCategory(oldCategory);

    }
}
