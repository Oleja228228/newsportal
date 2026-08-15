package com.newsportal.news_portal.mapper;

import com.newsportal.news_portal.dto.UserRequest;
import com.newsportal.news_portal.dto.UserResponse;
import com.newsportal.news_portal.entity.User;
import org.springframework.stereotype.Component;


@Component
public class UserMapper {


    public UserMapper(){}

    public UserResponse toResponse(User user){
        if(user == null)
            throw new IllegalArgumentException();

        UserResponse userResponse =  new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setEmail(user.getEmail());
        userResponse.setUsername(user.getUsername());
        userResponse.setRole(user.getRole());
        return userResponse;
    }

    public User toEntity(UserRequest request){
        if(request == null)
            throw new IllegalArgumentException();

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        return user;
    }
}
