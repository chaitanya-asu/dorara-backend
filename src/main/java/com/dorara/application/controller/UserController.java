package com.dorara.application.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dorara.application.dto.UpdateProfileRequest;
import com.dorara.application.dto.UserProfileDto;
import com.dorara.application.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public UserProfileDto getProfile() {
        return userService.getCurrentUser();
    }
    
    @PutMapping("/profile")
    public UserProfileDto updateProfile(@RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(request);
    }
}