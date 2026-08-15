package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.CategoryRequest;
import com.newsportal.news_portal.dto.CategoryResponse;
import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.entity.Category;
import com.newsportal.news_portal.mapper.CategoryMapper;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Operation(
            summary = "Get all categories",
            description = "Return list of all categories"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "category found")
    })
    @GetMapping
    public PageResponse<CategoryResponse> getAllCategories(@Parameter(hidden = true) Pageable pageable){
        Page<Category> categoryPage = categoryService.getAllCategories(pageable);

        Page<CategoryResponse> responsePage = categoryPage.map(categoryMapper::toResponse);

        return pageMapper.toResponse(responsePage);

    }
    @Operation(
            summary = "Get category by ID",
            description = "Return a single category by ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "400", description = "Invalid ID"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(@PathVariable("id") Long id){
        return categoryMapper.toResponse(categoryService.getCategoryById(id));
    }

    @Operation(
            summary = "Create category",
            description = "Creates a new news category"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "category created"),
            @ApiResponse(responseCode = "400", description = "Bad request parameters"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    public ResponseEntity<CategoryResponse> addCategory(@Valid @RequestBody CategoryRequest request){
        Category category =  categoryMapper.toEntity(request);
        Category savedCategory = categoryService.saveCategory(category);
        CategoryResponse response = categoryMapper.toResponse(savedCategory);
        URI location = URI.create("/categories/" + savedCategory.getId());
        return ResponseEntity.created(location).body(response);

    }

    @Operation(
            summary = "Delete category",
            description = "Delete category by ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid ID"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoryById(@PathVariable("id") Long id){
        categoryService.deleteCategoryById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update category",
            description = "Update category by ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated"),
            @ApiResponse(responseCode = "400", description = "Invalid ID"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable("id") Long id, @Valid @RequestBody CategoryRequest request){
        Category category = categoryService.updateCategory(id, categoryMapper.toEntity(request));
        return ResponseEntity.ok(categoryMapper.toResponse(category));
    }




}
