package com.example.orderservice.consumer;

import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PaymentStatusConsumer {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = "payment.success.queue")
    public void handlePaymentSuccess(String messageJson) {
        try {
            // JSON'dan ma'lumotlarni o'qiymiz
            JsonNode root = objectMapper.readTree(messageJson);
            String orderId = root.get("orderId").asText();
            String status = root.get("status").asText();

            if ("SUCCESS".equals(status)) {
                System.out.println(">>> To'lov qabul qilindi. Buyurtma tasdiqlanmoqda: " + orderId);
                orderService.confirmOrder(orderId);
            }

        } catch (Exception e) {
            System.err.println("To'lov statusini qayta ishlashda xatolik: " + e.getMessage());
        }
    }
}