package com.example.inventoryservice.controller;

import com.example.inventoryservice.dto.InventoryRequest;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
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
    public boolean check(
            @RequestParam String productName,
            @RequestParam Integer quantity
    ) {
        return inventoryService.isInStock(productName, quantity);
    }

    @PostMapping("/decrease")
    public void decrease(
            @RequestParam String productName,
            @RequestParam Integer quantity
    ) {
        inventoryService.decreaseStock(productName, quantity);
    }
}