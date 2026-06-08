package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.entity.Product;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Qo'shildi

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    @Transactional // Yangi mahsulot va ombor bitta tranzaksiyada saqlansin
    public Inventory addProduct(InventoryRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build();

        Product savedProduct = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .stock(request.getStock())
                .build();

        return inventoryRepository.save(inventory);
    }

    @Transactional(readOnly = true) // Faqat o'qish uchun tranzaksiya (tezroq ishlaydi)
    public List<Inventory> getAll() {
        return inventoryRepository.findAll();
    }

    @Transactional(readOnly = true) // Faqat o'qish uchun
    public boolean isInStock(UUID productId, Integer quantity) {
        // Kod yanada qisqartirildi va chiroyli holatga keltirildi
        return inventoryRepository.findByProductId(productId)
                .map(inventory -> inventory.getStock() >= quantity)
                .orElse(false);
    }

    @Transactional // Ombordan ma'lumot kamayganda xatolik bo'lsa, avtomat Rollback bo'ladi
    public void decreaseStock(UUID productId, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getStock() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        inventory.setStock(inventory.getStock() - quantity);
        inventoryRepository.save(inventory);

        System.out.println(">>> Ombor yangilandi. Mahsulot ID: " + productId + " | Yangi qoldiq: " + inventory.getStock());
    }
}