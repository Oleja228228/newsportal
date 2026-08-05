package com.newsportal.news_portal.mapper;

import com.newsportal.news_portal.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class PageMapper {

    public <T> PageResponse<T> toResponse(Page<T> page){
        return new PageResponse<>(page.getContent(), page.getNumber(),page.getSize(),  page.getTotalElements(), page.getTotalPages());
    }

}
