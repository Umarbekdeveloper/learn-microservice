package com.example.inventoryservice.dto;

import lombok.Data;

@Data
public class InventoryRequest {

    private String name;

    private Double price;

    private Integer stock;
}