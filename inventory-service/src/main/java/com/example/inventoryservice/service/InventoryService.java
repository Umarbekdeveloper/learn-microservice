package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.entity.Product;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public Inventory addProduct(InventoryRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build();

        // 1. Avval productni bazaga alohida saqlaymiz va saqlangan variantini olamiz
        Product savedProduct = productRepository.save(product);

        // 2. Keyin o'sha saqlangan productni inventoryga biriktiramiz
        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .stock(request.getStock())
                .build();

        return inventoryRepository.save(inventory);
    }

    public List<Inventory> getAll() {
        return inventoryRepository.findAll();
    }

    public boolean isInStock(UUID productId, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElse(null);

        return inventory != null && inventory.getStock() >= quantity;
    }

    public void decreaseStock(UUID productId, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getStock() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        inventory.setStock(inventory.getStock() - quantity);

        inventoryRepository.save(inventory);
    }
}