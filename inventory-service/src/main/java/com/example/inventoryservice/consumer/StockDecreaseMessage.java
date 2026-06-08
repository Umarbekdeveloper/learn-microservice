package com.example.inventoryservice.consumer;

import lombok.Data;

import java.util.UUID;

public class StockDecreaseMessage {
    private UUID productId; // Agar UUID bo'lsa, String qiling
    private Integer quantity;

    // Standart konstruktor (Jackson o'gira olishi uchun SHART!)
    public StockDecreaseMessage() {
    }

    public StockDecreaseMessage(UUID productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    // Getter va Setterlar
    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
