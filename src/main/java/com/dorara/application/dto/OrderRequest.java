package com.dorara.application.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrderRequest {

    private List<Item> items;

    @Getter
    @Setter
    public static class Item {
        private Long productId;
        private Integer quantity;
    }

}