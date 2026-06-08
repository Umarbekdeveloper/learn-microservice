package com.example.inventoryservice.controller;

import com.example.inventoryservice.dto.InventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public Inventory add(@RequestBody InventoryRequest request) {
        return inventoryService.addProduct(request);
    }

    @GetMapping
    public List<Inventory> getAll() {
        return inventoryService.getAll();
    }

    @GetMapping("/check")
    public boolean checkStock(@RequestParam UUID productId, @RequestParam Integer quantity) {
        System.out.println("Inventory-service: Mahsulot tekshirilmoqda. ID: " + productId + ", Miqdori: " + quantity);

        return quantity <= 100; // Agar so'ralgan miqdor 100 tadan kam bo'lsa yetarli deb hisoblaydi
    }

    @PostMapping("/decrease")
    public void decrease(
            @RequestParam UUID productId,
            @RequestParam Integer quantity
    ) {
        inventoryService.decreaseStock(productId, quantity);
    }
}