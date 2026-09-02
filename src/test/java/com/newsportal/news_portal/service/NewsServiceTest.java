package com.newsportal.news_portal.service;

import com.newsportal.news_portal.entity.*;
import com.newsportal.news_portal.exception.CategoryNotFoundException;
import com.newsportal.news_portal.exception.NewsNotFoundException;
import com.newsportal.news_portal.exception.UserNotFoundException;
import com.newsportal.news_portal.repository.CategoryRepository;
import com.newsportal.news_portal.repository.NewsCategoryRepository;
import com.newsportal.news_portal.repository.NewsRepository;
import com.newsportal.news_portal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NewsServiceTest {

    @Mock
    private NewsRepository newsRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private NewsCategoryRepository newsCategoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private Authentication authentication;
    @InjectMocks
    private NewsService newsService;

    void setUp(){
        String name= "testUser";
        User user =  new User();
        when(authentication.getName())
                .thenReturn("testUser");
        when(userRepository.findByUsername(name))
                .thenReturn(Optional.of(user));
        authentication.setAuthenticated(true);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        user.setRole(Role.ADMIN);
    }

    @Test
    void getNewsById_shouldReturnNews(){
        News repositoryNews = new News();
        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(repositoryNews));
        News serviceNews = newsService.getNewsById(5L);
        assertEquals(repositoryNews, serviceNews);
        verify(newsRepository).findById(5L);
    }

    @Test
    void getNewsById_shouldReturn404(){
        when(newsRepository.findById(999L))
                .thenReturn(Optional.empty());
        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.getNewsById(999L)
        );
    }

    @Test
    void getNewsById_ByZero_shouldReturn400(){
        assertThrows(
                IllegalArgumentException.class,
                () -> newsService.getNewsById(0L)
        );
    }

    @Test
    void getNewsById_ByNegative_shouldReturn400(){
        assertThrows(
                IllegalArgumentException.class,
                () -> newsService.getNewsById(-1L)
        );
    }

    @Test
    void saveNews_shouldReturnSaveNews(){
        News news = new News();
        when(newsRepository.save(news))
                .thenReturn(news);
        News result = newsService.saveNews(news);
        assertEquals(news, result);
        verify(newsRepository).save(news);
    }

    @Test
    void deleteNews_shouldDeleteNews(){
        setUp();
        News news =  new News();
        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(news));
        newsService.deleteNewsById(5L);
        verify(newsRepository).findById(5L);
        verify(newsCategoryRepository).deleteByNews_Id(5L);
        verify(newsRepository).deleteById(5L);
    }

    @Test
    void deleteNews_shouldReturn404(){
        when(newsRepository.findById(999L))
                .thenReturn(Optional.empty());
        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.deleteNewsById(999L)
        );
        verify(newsRepository).findById(999L);
        verify(newsCategoryRepository, never()).deleteByNews_Id(999L);
    }

    @Test
    void deleteNews_shouldReturn400(){
        assertThrows(
                IllegalArgumentException.class,
                () -> newsService.deleteNewsById(0L)
        );
    }

    @Test
    void getNews_WithoutFilter_shouldReturnNews(){
        Pageable pageable = PageRequest.of(0,10);
        Page<News> newsPage = new PageImpl<>(List.of(new News()));
        when((newsRepository.findAll(pageable)))
                .thenReturn(newsPage);
        Page<News> result = newsService.getNews(null, null, pageable);
        assertEquals(newsPage, result);
        verify(newsRepository).findAll(pageable);
    }

    @Test
    void getNews_WithSearch_shouldReturnNews(){
        Pageable pageable = PageRequest.of(0,10);
        Page<News> newsPage = new PageImpl<>(List.of(new News()));
        when(newsRepository.findAllByTitleContainingOrContentContaining("java", "java", pageable))
                .thenReturn(newsPage);
        Page<News> result = newsService.getNews("java", null, pageable);
        assertEquals(newsPage, result);
        verify(newsRepository).findAllByTitleContainingOrContentContaining("java", "java", pageable);
    }

    @Test
    void getNews_WithCategoryId_shouldReturnNews(){
        Pageable pageable = PageRequest.of(0,10);
        Page<News> newsPage = new PageImpl<>(List.of(new News()));
        when(newsRepository.findByNewsCategories_Category_Id(1L, pageable))
                .thenReturn(newsPage);
        Page<News> result = newsService.getNews(null, 1L, pageable);
        assertEquals(newsPage, result);
        verify(newsRepository).findByNewsCategories_Category_Id(1L, pageable);
    }

    @Test
    void getNews_WithFilter_shouldReturnNews(){
        Pageable pageable = PageRequest.of(0,10);
        Page<News> newsPage = new PageImpl<>(List.of(new News()));
        when(newsRepository.findBySearchWithCategoryId("java", 1L, pageable))
                .thenReturn(newsPage);
        Page<News> result = newsService.getNews("java", 1L, pageable);
        assertEquals(newsPage, result);
        verify(newsRepository).findBySearchWithCategoryId("java", 1L, pageable);
    }

    @Test
    void getNews_WithInvalidCategoryId_shouldReturn400(){
        assertThrows(
                IllegalArgumentException.class,
                () -> newsService.getNews(null, 0L, PageRequest.of(1,10))
        );
    }

    @Test
    void updateNews_WithoutCategory_shouldUpdateNews(){
        setUp();
        News oldNews = new News();
        News newNews = new News();
        oldNews.setTitle("Old news");
        oldNews.setContent("Old news");
        newNews.setContent("New news");
        newNews.setTitle("New news");
        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(oldNews));
        newsService.updateNews(5L, newNews, null);
        assertEquals(oldNews.getTitle(), newNews.getTitle());
        assertEquals(oldNews.getContent(), newNews.getContent());
        verify(newsRepository).findById(5L);
        verify(newsRepository).save(oldNews);

    }

    @Test
    void updateNews_WithEmptyCategory_shouldUpdateNews(){
        setUp();
        News oldNews = new News();
        News newNews = new News();
        ReflectionTestUtils.setField(oldNews, "id", 5L);
        oldNews.setTitle("Old news");
        oldNews.setContent("Old news");
        newNews.setContent("New news");
        newNews.setTitle("New news");
        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(oldNews));
        newsService.updateNews(5L, newNews, List.of());
        assertEquals(oldNews.getTitle(), newNews.getTitle());
        assertEquals(oldNews.getContent(), newNews.getContent());
        verify(newsRepository).findById(5L);
        verify(newsRepository).save(oldNews);
        verify(newsCategoryRepository).deleteByNews_Id(5L);
    }

    @Test
    void updateNews_WithCategory_shouldUpdateNews(){
        setUp();
        Category category1 = new Category();
        Category category2 = new Category();
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category1));
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category2));

        News oldNews = new News();
        News newNews = new News();
        ReflectionTestUtils.setField(oldNews, "id", 5L);
        oldNews.setTitle("Old news");
        oldNews.setContent("Old news");
        newNews.setContent("New news");
        newNews.setTitle("New news");
        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(oldNews));
        newsService.updateNews(5L, newNews, List.of(1L,2L));
        assertEquals(oldNews.getTitle(), newNews.getTitle());
        assertEquals(oldNews.getContent(), newNews.getContent());

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).findById(2L);
        verify(newsCategoryRepository).deleteByNews_Id(5L);
        verify(newsCategoryRepository, times(2)).save(any(NewsCategory.class));
        verify(newsRepository).save(oldNews);
    }

    @Test
    void updateNews_WithNonExistingCategory_shouldThrowException() {
        setUp();
        News oldNews = new News();
        News newNews = new News();

        ReflectionTestUtils.setField(oldNews, "id", 5L);

        when(newsRepository.findById(5L))
                .thenReturn(Optional.of(oldNews));

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoryNotFoundException.class,
                () -> newsService.updateNews(5L, newNews, List.of(999L))
        );

        verify(newsRepository).findById(5L);
        verify(newsCategoryRepository).deleteByNews_Id(5L);
        verify(categoryRepository).findById(999L);
        verify(newsCategoryRepository, never())
                .save(any(NewsCategory.class));
    }

    @Test
    void savedNewsWithCategory_WithoutCategory_shouldSaveNews(){
        setUp();
        News news = new News();
        when(newsRepository.save(news))
                .thenReturn(news);
        News result = newsService.savedNewsWithCategories(news, null);
        assertEquals(news, result);
        verify(newsRepository).save(news);
    }

    @Test
    void savedWithCategory_WithCategory_shouldSaveNews(){
        setUp();
        News news = new News();
        Category category1 = new Category();
        Category category2 = new Category();
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category1));
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category2));
        when(newsRepository.save(news))
                .thenReturn(news);
        News result = newsService.savedNewsWithCategories(news, List.of(1L,2L));
        assertEquals(news, result);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).findById(2L);
        verify(newsRepository).save(news);
        verify(newsCategoryRepository, times(2)).save(any(NewsCategory.class));
    }

    @Test
    void savedNewsWithCategory_WithNonExistingCategory_shouldThrowException(){
        setUp();
        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());
        assertThrows(
                CategoryNotFoundException.class,
                () -> newsService.savedNewsWithCategories(new News(), List.of(999L))
        );
        verifyNoInteractions(newsCategoryRepository);
    }
}
