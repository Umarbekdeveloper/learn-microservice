package com.example.paymentservice.consumer;

import com.example.paymentservice.dto.OrderCreatedMessage;
import com.example.paymentservice.entity.UserBalance;
import com.example.paymentservice.repository.UserBalanceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate; // Importni tekshiring
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;


@Component
public class PaymentConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserBalanceRepository userBalanceRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate; // <--- Mana bu yerga inject qildik

    @RabbitListener(queues = "order.created.queue")
    @Transactional
    public void consumeOrderCreated(String messageJson) {
        try {
            // 1-usul: "Double serialization" muammosini hal qilish
            String cleanJson = messageJson;
            if (messageJson.startsWith("\"") && messageJson.endsWith("\"")) {
                // Agar xabar string ichidagi string bo'lsa, uni tozalaymiz
                cleanJson = objectMapper.readValue(messageJson, String.class);
            }

            // Endi haqiqiy DTO ga aylantiramiz
            OrderCreatedMessage message = objectMapper.readValue(cleanJson, OrderCreatedMessage.class);

            System.out.println(">>> To'lov so'rovi keldi. Buyurtma ID: " + message.getOrderId());

            // 1. Foydalanuvchini bazadan qidiramiz
            UserBalance userBalance = userBalanceRepository.findByUserId(message.getUserId())
                    .orElseThrow(() -> new RuntimeException("Foydalanuvchi topilmadi"));

            // 2. Pul yetarli ekanligini tekshiramiz
            if (userBalance.getBalance().compareTo(message.getTotalAmount()) >= 0) {
                userBalance.setBalance(userBalance.getBalance().subtract(message.getTotalAmount()));
                userBalanceRepository.save(userBalance);

                System.out.println("✅ To'lov muvaffaqiyatli!");

                // MUVAFFAQIYATLI XABARNI YUBORISH
                Map<String, String> response = new HashMap<>();
                response.put("orderId", message.getOrderId());
                response.put("status", "SUCCESS");

                rabbitTemplate.convertAndSend("payment.success.queue", objectMapper.writeValueAsString(response));

            } else {
                System.out.println("❌ Mablag' yetarli emas!");
            }

        } catch (Exception e) {
            System.err.println("To'lovni qayta ishlashda xatolik: " + e.getMessage());
            e.printStackTrace(); // Xatolik qayerdaligini aniqroq ko'rish uchun
        }
    }
}