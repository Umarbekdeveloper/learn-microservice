package com.example.inventoryservice.consumer;

import com.example.inventoryservice.config.RabbitConfig;
import com.example.inventoryservice.dto.InventoryCheckMessage;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryConsumer {

    private final InventoryRepository inventoryRepository;

    @RabbitListener(queues = RabbitConfig.CHECK_QUEUE)
    public void receive(InventoryCheckMessage message) {

        Inventory inventory =
                inventoryRepository
                        .findByProductId(message.getProductId())
                        .orElse(null);

        if (inventory == null) {
            System.out.println("Product not found");
            return;
        }

        if (inventory.getStock() >= message.getQuantity()) {
            System.out.println("Stock available");
        } else {
            System.out.println("Not enough stock");
        }
    }
}