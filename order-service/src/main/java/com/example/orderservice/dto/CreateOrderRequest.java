package com.example.orderservice.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateOrderRequest {

    private UUID productId;

    private String productName;

    private Integer quantity;

    private Double price;
}
