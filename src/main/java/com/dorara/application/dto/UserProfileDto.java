package com.dorara.application.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {

    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String role;
}