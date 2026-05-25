package com.example.orderservice.dto;

import lombok.Data;

@Data
public class CreateOrderRequest {

    private String productName;

    private Integer quantity;

    private Double price;
}
