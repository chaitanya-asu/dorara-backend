package com.dorara.application.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String title;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
    private Double rating;
}