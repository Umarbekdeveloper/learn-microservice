package com.example.orderservice.service;

import com.example.orderservice.client.InventoryClient;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.StockDecreaseMessage;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.fasterxml.jackson.databind.ObjectMapper; // Xabarni JSON String qilish uchun qo'shildi
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper; // JSON obyektlar bilan ishlash uchun inject qilindi

    @Transactional
    public Order createOrder(CreateOrderRequest request, UUID userId) {
        System.out.println("Order-service: " + userId + " tomonidan buyurtma yaratilmoqda...");

        // 1. OpenFeign orqali omborda mahsulot bor-yo'qligini tekshirish (Sinxron)
        boolean isAvailable = inventoryClient.checkStock(request.getProductId(), request.getQuantity());

        if (!isAvailable) {
            throw new RuntimeException("Kechirasiz, omborda bunday miqdorda mahsulot qolmagan!");
        }

        // 2. Buyurtmani tayyorlash va bazaga saqlash
        Order order = new Order();
        order.setProductName(request.getProductName());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        order.setUserId(userId);

        // STATUS endi NEW emas, PENDING (To'lov kutilmoqda) bo'ladi
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        // 3. TO'LOV UCHUN XABAR TAYYORLASH VA RABBITMQ GA YUBORISH
        try {
            // Umumiy summani hisoblaymiz: price * quantity
            BigDecimal totalAmount = request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

            // payment-service kutayotgan DTO formatida Map (yoki yangi DTO klass) tayyorlaymiz
            Map<String, Object> paymentMessage = new HashMap<>();
            paymentMessage.put("orderId", savedOrder.getId().toString());
            paymentMessage.put("userId", userId.toString());
            paymentMessage.put("totalAmount", totalAmount);

            // Obyektni JSON String formatiga o'giramiz (boshqa servis bemalol o'qishi uchun)
            String jsonMessage = objectMapper.writeValueAsString(paymentMessage);

            // RabbitMQ ga yuborish (To'lov navbatiga)
            rabbitTemplate.convertAndSend("order.created.queue", jsonMessage);

            System.out.println(">>> To'lov so'rovi RabbitMQ orqali payment-service'ga yuborildi. Summa: " + totalAmount);

        } catch (Exception e) {
            System.err.println("RabbitMQ ga to'lov xabarini yuborishda xatolik: " + e.getMessage());
            throw new RuntimeException("Buyurtma yaratildi, lekin to'lov tizimiga uzatishda xatolik yuz berdi!");
        }

        return savedOrder;
    }

    public List<Order> getMyOrders(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order getById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional
    public Order update(UUID id, CreateOrderRequest req) {
        Order order = getById(id);
        order.setProductName(req.getProductName());
        order.setQuantity(req.getQuantity());
        order.setPrice(req.getPrice());
        return orderRepository.save(order);
    }

    @Transactional
    public void delete(UUID id) {
        orderRepository.deleteById(id);
    }

    @Transactional
    public void confirmOrder(String orderId) {
        // 1. Bazadan buyurtmani topamiz
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new RuntimeException("Buyurtma topilmadi"));

        // 2. Holatni yangilaymiz
        order.setStatus("COMPLETED");
        orderRepository.save(order);

        // 3. ENDI inventory-service ga stockni kamaytirish uchun yakuniy buyruqni jo'natamiz
        // Chunki pul to'landi, endi mahsulotni ombordan ayirib tashlash mumkin!
        StockDecreaseMessage message = new StockDecreaseMessage(order.getProductId(), order.getQuantity());
        rabbitTemplate.convertAndSend("inventory.check.queue", message);

        System.out.println("✅ Buyurtma muvaffaqiyatli yakunlandi va ombor yangilandi: " + orderId);
    }
}