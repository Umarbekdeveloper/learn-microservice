package com.example.orderservice.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class OrderResponse {

    private UUID id;
    private String productName;
    private Integer quantity;
    private Double price;
    private String status;
}
