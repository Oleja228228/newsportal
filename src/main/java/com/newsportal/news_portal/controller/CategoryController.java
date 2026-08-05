package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.CategoryRequest;
import com.newsportal.news_portal.dto.CategoryResponse;
import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.entity.Category;
import com.newsportal.news_portal.mapper.CategoryMapper;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    private final PageMapper pageMapper;

    public CategoryController(CategoryMapper categoryMapper, CategoryService categoryService, PageMapper pageMapper){
        this.categoryMapper = categoryMapper;
        this.categoryService = categoryService;
        this.pageMapper = pageMapper;
    }

    @GetMapping
    public PageResponse<CategoryResponse> getAllCategories(Pageable pageable){
        Page<Category> categoryPage = categoryService.getAllCategories(pageable);

        Page<CategoryResponse> responsePage = categoryPage.map(categoryMapper::toResponse);

        return pageMapper.toResponse(responsePage);

    }

    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(@PathVariable("id") Long id){
        return categoryMapper.toResponse(categoryService.getCategoryById(id));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> addCategory(@Valid @RequestBody CategoryRequest request){
        Category category =  categoryMapper.toEntity(request);
        Category savedCategory = categoryService.saveCategory(category);
        CategoryResponse response = categoryMapper.toResponse(savedCategory);
        URI location = URI.create("/categories/" + savedCategory.getId());
        return ResponseEntity.created(location).body(response);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoryById(@PathVariable("id") Long id){
        categoryService.deleteCategoryById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable("id") Long id, @Valid @RequestBody CategoryRequest request){
        Category category = categoryService.updateCategory(id, categoryMapper.toEntity(request));
        return ResponseEntity.ok(categoryMapper.toResponse(category));
    }




}
