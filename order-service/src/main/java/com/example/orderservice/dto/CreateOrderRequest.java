package com.example.orderservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateOrderRequest {

    private UUID productId;

    private String productName;

    private Integer quantity;

    private BigDecimal price;
}
