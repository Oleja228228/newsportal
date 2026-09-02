package com.newsportal.news_portal.controller;


import com.newsportal.news_portal.dto.PageResponse;
import com.newsportal.news_portal.dto.UserRequest;
import com.newsportal.news_portal.dto.UserResponse;
import com.newsportal.news_portal.dto.UserRoleRequest;
import com.newsportal.news_portal.entity.User;
import com.newsportal.news_portal.mapper.PageMapper;
import com.newsportal.news_portal.mapper.UserMapper;
import com.newsportal.news_portal.service.UserService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final PageMapper pageMapper;

    public UserController(UserService userService, UserMapper userMapper, PageMapper pageMapper){
        this.userMapper = userMapper;
        this.userService = userService;
        this.pageMapper = pageMapper;
    }

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid values"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRequest request){
        User savedUser = userService.registerUser(request);
        UserResponse response = userMapper.toResponse(savedUser);
        URI location = URI.create("/users/" + savedUser.getId() );
        return ResponseEntity.created(location).body(response);
    }


    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status is change"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{id}/role")
    public ResponseEntity<UserResponse> changeRole(
            @PathVariable Long id,
            @Valid @RequestBody UserRoleRequest request){

        User user = userService.changeRole(id, request.getRole());
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication){
        User user = userService.getCurrentUser(authentication);
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    @GetMapping
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users found")
    })
    public PageResponse<UserResponse> getAllUsers(@Parameter(hidden = true)Pageable pageable){
        Page<User> userPage = userService.getAllUsers(pageable);
        Page<UserResponse> responsePage = userPage.map(userMapper::toResponse);
        return pageMapper.toResponse(responsePage);

    }

}
