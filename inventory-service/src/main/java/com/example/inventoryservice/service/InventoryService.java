package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public Inventory addProduct(InventoryRequest request) {

        Inventory inventory = Inventory.builder()
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .build();

        return inventoryRepository.save(inventory);
    }

    public List<Inventory> getAll() {
        return inventoryRepository.findAll();
    }

    public boolean isInStock(String productName, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductName(productName)
                .orElse(null);

        return inventory != null && inventory.getQuantity() >= quantity;
    }

    public void decreaseStock(String productName, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductName(productName)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getQuantity() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);

        inventoryRepository.save(inventory);
    }
}
