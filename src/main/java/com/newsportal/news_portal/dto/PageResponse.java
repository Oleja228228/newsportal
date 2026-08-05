package com.newsportal.news_portal.dto;

import java.util.ArrayList;
import java.util.List;

public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public PageResponse(List<T> content, int page, int size, long totalElements, int totalPages){
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalPages =totalPages;
        this.totalElements = totalElements;
    }
    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public List<T> getContent() {
        return List.copyOf(content);
    }
}
