package com.example.orderservice.client;

import com.example.orderservice.security.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.UUID;

@FeignClient(
        name = "inventory-service",
        // dynamic URL: Agar muhitda o'zgaruvchi bo'lsa uni oladi, bo'lmasa localhost:8083 ga ulanadi
        url = "${INVENTORY_SERVICE_URL:http://localhost:8083}",
        path = "/api/inventory",
        configuration = FeignClientConfig.class
)
public interface InventoryClient {

    @GetMapping("/check")
    boolean checkStock(@RequestParam("productId") UUID productId, @RequestParam("quantity") Integer quantity);
}