package com.dorara.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String username;
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String address;
}