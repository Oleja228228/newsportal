package com.newsportal.news_portal.service;

import com.newsportal.news_portal.dto.UserRequest;
import com.newsportal.news_portal.entity.Role;
import com.newsportal.news_portal.entity.User;
import com.newsportal.news_portal.exception.UserAlreadyExistsException;
import com.newsportal.news_portal.exception.UserNotFoundException;
import com.newsportal.news_portal.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public User registerUser(UserRequest userRequest){
        if(!userRepository.findByUsername(userRequest.getUsername()).isEmpty())
            throw new UserAlreadyExistsException("Username already exists");
        if(!userRepository.findByEmail(userRequest.getEmail()).isEmpty())
            throw new UserAlreadyExistsException("Email already exists");

        User user =  new User();
        user.setEmail(userRequest.getEmail());
        user.setUsername(userRequest.getUsername());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    public User changeRole(Long id, Role role){
        User user = userRepository.findById(id).orElseThrow(() ->
                new UserNotFoundException("User not found"));
        user.setRole(role);
        return userRepository.save(user);
    }

    public User getCurrentUser(Authentication authentication){
        String username = authentication.getName();
        return userRepository.findByUsername(username).orElseThrow(() ->
                new UserNotFoundException("User not found"));
    }

    public Page<User> getAllUsers(Pageable pageable){
        return userRepository.findAll(pageable);
    }
}
