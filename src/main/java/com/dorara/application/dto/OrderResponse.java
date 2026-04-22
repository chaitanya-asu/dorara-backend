package com.dorara.application.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderResponse {

    private Long id;
    private Double totalAmount;
    private String status;

    // 🔥 ADD THESE
    private String razorpayOrderId;
    private Double amount;

    private List<Item> items;

    @Getter
    @Setter
    public static class Item {
        private Long productId;
        private String productName;
        private String imageUrl;
        private Integer quantity;
        private Double price;
    }
}