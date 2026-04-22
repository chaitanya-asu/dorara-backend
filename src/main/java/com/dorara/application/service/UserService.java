package com.dorara.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dorara.application.dto.UpdateProfileRequest;
import com.dorara.application.dto.UserProfileDto;
import com.dorara.application.entity.User;
import com.dorara.application.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserProfileDto getCurrentUser() {

        // ✅ Get email from JWT (via SecurityContext)
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // ✅ Fetch user from DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Convert to DTO
        return new UserProfileDto(
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole().name()
        );
    }
    
    public UserProfileDto updateProfile(UpdateProfileRequest request) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        userRepository.save(user);

        return new UserProfileDto(
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole().name()
        );
    }
}