package com.example.orderservice.service;

import com.example.orderservice.client.InventoryClient;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    // Metod endi alohida o'zgaruvchilarni emas, tayyor Request DTO-ni qabul qiladi
    public String createOrder(CreateOrderRequest request, UUID userId) {
        System.out.println("Order-service: " + userId + " tomonidan buyurtma yaratilmoqda...");

        // DTO ichidan productId va quantity ni ajratib olamiz (getters nomlarini tekshirib oling, odatda getProductId va getQuantity bo'ladi)
        boolean isAvailable = inventoryClient.checkStock(request.getProductId(), request.getQuantity());

        if (!isAvailable) {
            throw new RuntimeException("Kechirasiz, omborda bunday miqdorda mahsulot qolmagan!");
        }

        // Buyurtmani bazaga saqlash mantiqi...
        // orderRepository.save(...);

        return "Buyurtma muvaffaqiyatli yaratildi!";
    }

//    public Order createOrder(CreateOrderRequest req, UUID userId) {
//
//        Order order = new Order();
//        order.setProductName(req.getProductName());
//        order.setQuantity(req.getQuantity());
//        order.setPrice(req.getPrice());
//        order.setUserId(userId);
//        order.setStatus("NEW");
//        order.setCreatedAt(LocalDateTime.now());
//
//        return orderRepository.save(order);
//    }

    public List<Order> getMyOrders(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order getById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Order update(UUID id, CreateOrderRequest req) {

        Order order = getById(id);

        order.setProductName(req.getProductName());
        order.setQuantity(req.getQuantity());
        order.setPrice(req.getPrice());

        return orderRepository.save(order);
    }

    public void delete(UUID id) {
        orderRepository.deleteById(id);
    }
}