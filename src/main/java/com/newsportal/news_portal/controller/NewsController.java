package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.mapper.NewsMapper;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/news")
public class NewsController {
    private final NewsMapper newsMapper;
    private final NewsService newsService;
    private final PageMapper pageMapper;

    public NewsController(NewsService newsService, NewsMapper newsMapper, PageMapper pageMapper){
        this.newsService = newsService;
        this.newsMapper = newsMapper;
        this.pageMapper = pageMapper;
    }

    @Operation(
            summary = "Get news",
            description = "Returns a paginated list of news with optional search and category filtering"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "news found"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    @GetMapping
    public PageResponse<NewsResponse> getAllNews(@RequestParam(required = false) Long categoryId, @RequestParam(required = false) String search,
                                                 @PageableDefault(size = 10, sort = {"createdAt"}
                                                         , direction = Sort.Direction.DESC)
                                                 @Parameter(hidden = true) Pageable pageable){
        Page<News> newsPage;
        newsPage = newsService.getNews(search, categoryId, pageable);
        Page<NewsResponse> responsePage = newsPage.map(newsMapper::toResponse);
        return pageMapper.toResponse(responsePage);
        }

    @Operation(
            summary = "Get news by ID",
            description = "Returns a single news article by its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "News found"),
            @ApiResponse(responseCode = "400", description = "Invalid ID"),
            @ApiResponse(responseCode = "404", description = "News not found")
    })
    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable("id") Long id){
        return newsMapper.toResponse(newsService.getNewsById(id));
    }

    @Operation(
            summary = "Create news",
            description = "Creates a new news article with optional categories"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "News created"),
            @ApiResponse(responseCode = "400", description = "Invalid values"),
            @ApiResponse(responseCode = "404", description = "Category not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    public ResponseEntity<NewsResponse> addNews(@Valid @RequestBody NewsRequest request) {
        News news = newsMapper.toEntity(request);
        News savedNews = newsService.savedNewsWithCategories(news, request.getCategoryIds());
        NewsResponse response = newsMapper.toResponse(savedNews);
        URI location = URI.create("/news/" + savedNews.getId());

        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Delete news",
            description = "Deletes a news article by its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "News delete"),
            @ApiResponse(responseCode = "400", description = "Invalid ID"),
            @ApiResponse(responseCode = "404", description = "News not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNewsById(@PathVariable("id") Long id){
        newsService.deleteNewsById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update News",
            description = "Updates an existing news article and its categories"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "News update"),
            @ApiResponse(responseCode = "400", description = "Invalid id"),
            @ApiResponse(responseCode = "404", description = "News not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{id}")
    public ResponseEntity<NewsResponse> updateNews(@PathVariable("id") Long id
            ,@Valid @RequestBody NewsRequest request){
        News updateNews = newsService.updateNews(
                id,
                newsMapper.toEntity(request),
                request.getCategoryIds()
        );
        return ResponseEntity.ok(newsMapper.toResponse(updateNews));
    }
}
