package com.dorara.application.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/test")
    public String adminOnly() {
        return "Hello Admin!";
    }
}