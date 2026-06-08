package com.example.inventoryservice.consumer;

import com.example.inventoryservice.service.InventoryService; // Servisingizning aniq paketi (nomini tekshiring)
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InventoryConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InventoryService inventoryService; // <<< MANA SHU QATOR QOLIB KETGAN

    @RabbitListener(queues = "inventory.check.queue")
    public void consumeStockDecrease(String messageJson) {
        try {
            StockDecreaseMessage message = objectMapper.readValue(messageJson, StockDecreaseMessage.class);
            System.out.println("Xabar keldi! Mahsulot ID: " + message.getProductId() + ", Miqdori: " + message.getQuantity());

            // Endi bu yerda xato yo'qoladi va metod ishlaydi!
            inventoryService.decreaseStock(message.getProductId(), message.getQuantity());

        } catch (Exception e) {
            System.err.println("Xatolik: " + e.getMessage());
        }
    }
}