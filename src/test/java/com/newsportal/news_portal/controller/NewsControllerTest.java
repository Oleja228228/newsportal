package com.newsportal.news_portal.controller;

import com.newsportal.news_portal.dto.NewsRequest;
import com.newsportal.news_portal.dto.NewsResponse;
import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.entity.News;
import com.newsportal.news_portal.exception.CategoryNotFoundException;
import com.newsportal.news_portal.exception.NewsNotFoundException;
import com.newsportal.news_portal.mapper.NewsMapper;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.service.NewsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NewsController.class)
public class NewsControllerTest {

    @MockitoBean
    private NewsService newsService;
    @MockitoBean
    private PageMapper pageMapper;
    @MockitoBean
    private NewsMapper newsMapper;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getNewsBy_shouldReturn200() throws Exception{
        News news = new News();
        NewsResponse response = new NewsResponse();
        response.setId(5L);
        response.setTitle("Test news");
        response.setContent("Test content");

        when(newsService.getNewsById(5L)).thenReturn(news);
        when(newsMapper.toResponse(news)).thenReturn(response);
        mockMvc.perform(get("/news/5"))
                .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(5))
                                .andExpect(jsonPath("$.title").value("Test news"))
                                        .andExpect(jsonPath("$.content").value("Test content"));
        verify(newsService).getNewsById(5L);
        verify(newsMapper).toResponse(news);
    }

    @Test
    void getNewsBy_shouldReturn404() throws Exception{
        when(newsService.getNewsById(5L)).thenThrow(new NewsNotFoundException("News not found"));
        mockMvc.perform(get("/news/5")).andExpect(status().isNotFound());
        verify(newsService).getNewsById(5L);
    }

    @Test
    void getNewsBy_shouldReturn400() throws Exception{
        when(newsService.getNewsById(0L)).thenThrow(new IllegalArgumentException("Invalid id"));
        mockMvc.perform(get("/news/0")).andExpect(status().isBadRequest());
        verify(newsService).getNewsById(0L);
    }

    @Test
    void getNews_shouldReturn200() throws Exception{
        News news = new News();
        NewsResponse newsResponse = new NewsResponse();
        Page<News> newsPage = new PageImpl<>(List.of(news));
        when(newsService.getNews(isNull(), isNull(), any()))
                .thenReturn(newsPage);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);
        Page<NewsResponse> responsePage =
                new PageImpl<>(List.of(newsResponse));
        PageResponse<NewsResponse> pageResponse = new PageResponse<>(responsePage.getContent(), 1, 1, 1L, 1);
        when(pageMapper.toResponse(responsePage))
                .thenReturn(pageResponse);
        mockMvc.perform(get("/news")).andExpect(status().isOk());
        verify(newsService).getNews(isNull(), isNull(), any());
        verify(newsMapper).toResponse(news);
        verify(pageMapper).toResponse(responsePage);

    }

    @Test
    void getNews_shouldFilterBySearch() throws Exception{
        News news =  new News();
        NewsResponse newsResponse =  new NewsResponse();
        Page<News> newsPage = new PageImpl<>(List.of(news));
        when(newsService.getNews(eq("java"), isNull(), any(Pageable.class)))
                .thenReturn(newsPage);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);
        Page<NewsResponse> responsePage = new PageImpl<>(List.of(newsResponse));
        PageResponse<NewsResponse> pageResponse = new PageResponse<>(responsePage.getContent(), 1,1,1L,1);
        when(pageMapper.toResponse(responsePage))
                .thenReturn(pageResponse);
        mockMvc.perform(get("/news").param("search", "java"))
                .andExpect(status().isOk());
        verify(newsService).getNews(eq("java"), isNull(), any(Pageable.class));
        verify(newsMapper).toResponse(news);
        verify(pageMapper).toResponse(responsePage);
    }

    @Test
    void getNews_shouldFilterByCategoryId() throws Exception{
        News news =  new News();
        NewsResponse newsResponse = new NewsResponse();
        Page<News> newsPage = new PageImpl<>(List.of(news));
        when(newsService.getNews(isNull(), eq(1L), any(Pageable.class)))
                .thenReturn(newsPage);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);
        Page<NewsResponse> responsePage = new PageImpl<>(List.of(newsResponse));
        PageResponse<NewsResponse> pageResponse = new PageResponse<>(responsePage.getContent(), 1, 1, 1L,1);
        when(pageMapper.toResponse(responsePage))
                .thenReturn(pageResponse);
        mockMvc.perform(get("/news").param("categoryId", "1"))
                .andExpect(status().isOk());
        verify(newsService).getNews(isNull(), eq(1L), any(Pageable.class));
        verify(newsMapper).toResponse(news);
        verify(pageMapper).toResponse(responsePage);


    }

    @Test
    void getNews_shouldFilterBySearchAndCategoryId() throws Exception{
        News news = new News();
        NewsResponse newsResponse =  new NewsResponse();
        Page<News> newsPage = new PageImpl<>(List.of(news));
        when(newsService.getNews(eq("java"), eq(1L), any(Pageable.class)))
                .thenReturn(newsPage);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);
        Page<NewsResponse> responsePage = new PageImpl<>(List.of(newsResponse));
        PageResponse<NewsResponse> pageResponse = new PageResponse<>(
                responsePage.getContent()
                ,1
                ,1
                ,1L
                ,1);
        when(pageMapper.toResponse(responsePage))
                .thenReturn(pageResponse);
        mockMvc.perform(get("/news").
                param("search", "java")
                .param("categoryId", "1"))
                .andExpect(status().isOk());
        verify(newsService).getNews(eq("java"), eq(1L), any(Pageable.class));
        verify(newsMapper).toResponse(news);
        verify(pageMapper).toResponse(responsePage);
    }

    @Test
    void getNews_shouldReturn400() throws Exception{
        when(newsService.getNews(isNull(), eq(0L), any(Pageable.class)))
                .thenThrow(new IllegalArgumentException("Invalid ID"));
        mockMvc.perform(get("/news").param("categoryId", "0"))
                .andExpect(content().string("Invalid ID"));
        verify(newsService).getNews(isNull(), eq(0L), any(Pageable.class));
    }

    @Test
    void addNews_shouldReturn200() throws Exception{
        News news = new News();
        NewsResponse newsResponse = new NewsResponse();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.savedNewsWithCategories(eq(news), isNull()))
                .thenReturn(news);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);

        mockMvc.perform(post("/news").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Test news",
                                    "content": "Test content"
                                }
                                """))
                .andExpect(status().isCreated());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).savedNewsWithCategories(eq(news), isNull());
        verify(newsMapper).toResponse(news);

    }

    @Test
    void addNews_withCategoriesId() throws Exception{
        News news = new News();
        NewsResponse newsResponse = new NewsResponse();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.savedNewsWithCategories(news,List.of(1L,2L)))
                .thenReturn(news);
        when(newsMapper.toResponse(news))
                .thenReturn(newsResponse);
        mockMvc.perform(post("/news").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Test news",
                                    "content": "Test content",
                                    "categoryIds": [1,2]
                                }
                                """))
                .andExpect(status().isCreated());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).savedNewsWithCategories(news, List.of(1L,2L));
        verify(newsMapper).toResponse(news);

    }

    @Test
    void addNews_WithoutTitle() throws Exception{
        mockMvc.perform(post("/news").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                               "content": "Test content"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addNews_withBlankTitle() throws Exception{
        mockMvc.perform(post("/news").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                               "title": "",
                               "content": "Test content"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addNews_withNonExistingCategory_shouldReturn404() throws Exception{
        News news = new News();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.savedNewsWithCategories(news, List.of(999L)))
                .thenThrow(new CategoryNotFoundException("Category not found"));
        mockMvc.perform(post("/news").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                               "title": "Test news",
                               "content": "Test content",
                               "categoryIds": [999]
                        }
                        """))
                .andExpect(status().isNotFound());
        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).savedNewsWithCategories(news, List.of(999L));
    }

    @Test
    void deleteNews_shouldReturn204() throws Exception{
        mockMvc.perform(delete("/news/5"))
                .andExpect(status().isNoContent());
        verify(newsService).deleteNewsById(5L);
    }

    @Test
    void deleteNews_shouldReturn404() throws Exception{
        doThrow(new NewsNotFoundException("News not found"))
                .when(newsService)
                .deleteNewsById(5L);


        mockMvc.perform(delete("/news/5"))
                .andExpect(status().isNotFound());

        verify(newsService).deleteNewsById(5L);
    }

    @Test
    void deleteNews_shouldReturn400() throws Exception{
        doThrow(new IllegalArgumentException("Invalid ID"))
                .when(newsService)
                .deleteNewsById(0L);

        mockMvc.perform(delete("/news/0"))
                .andExpect(status().isBadRequest());

        verify(newsService).deleteNewsById(0L);
    }

    @Test
    void putNews_shouldReturn200() throws Exception{
        News news = new News();
        NewsResponse newsResponse = new NewsResponse();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.updateNews(eq(1L), eq(news), isNull()))
                .thenReturn(news);
        when((newsMapper.toResponse(news)))
                .thenReturn(newsResponse);

        mockMvc.perform(put("/news/1").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Test news",
                            "content": "test content"
                        }
                        """))
                        .andExpect(status().isOk());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).updateNews(eq(1L), eq(news), isNull());
        verify(newsMapper).toResponse(news);

    }

    @Test
    void putNews_withCategoryIds_shouldReturn200() throws Exception{
        News news = new News();
        NewsResponse newsResponse = new NewsResponse();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.updateNews(eq(1L), eq(news), eq(List.of(1L,2L))))
                .thenReturn(news);
        when((newsMapper.toResponse(news)))
                .thenReturn(newsResponse);

        mockMvc.perform(put("/news/1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Test news",
                            "content": "test content",
                            "categoryIds": [1,2]
                        }
                        """))
                .andExpect(status().isOk());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).updateNews(eq(1L), eq(news), eq(List.of(1L,2L)));
        verify(newsMapper).toResponse(news);

    }

    @Test
    void putNews_shouldReturn404() throws Exception{
        News news = new News();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.updateNews(eq(999L), eq(news), isNull()))
                .thenThrow(new NewsNotFoundException("News not found"));

        mockMvc.perform(put("/news/999").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Test news",
                            "content": "test content"
                        }
                        """))
                .andExpect(status().isNotFound());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).updateNews(eq(999L), eq(news), isNull());

    }

    @Test
    void putNews_shouldReturn400() throws Exception{
        News news = new News();
        when(newsMapper.toEntity(any(NewsRequest.class)))
                .thenReturn(news);
        when(newsService.updateNews(eq(0L), eq(news), isNull()))
                .thenThrow(new IllegalArgumentException("Invalid ID"));

        mockMvc.perform(put("/news/0").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Test news",
                            "content": "test content"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(newsMapper).toEntity(any(NewsRequest.class));
        verify(newsService).updateNews(eq(0L), eq(news), isNull());
    }

    @Test
    void putNews_withNonTitle() throws Exception{
        mockMvc.perform(put("/news/1").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "content": "test content"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }
}