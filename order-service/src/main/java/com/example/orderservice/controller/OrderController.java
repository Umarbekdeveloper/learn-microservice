package com.example.orderservice.controller;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.entity.Order;
import com.example.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Order create(@RequestBody CreateOrderRequest req) { // Servis endi String emas, Order qaytaryapti
        UUID userId = getCurrentUserId();
        return orderService.createOrder(req, userId);
    }

    @GetMapping("/my")
    public List<Order> myOrders() {
        UUID userId = getCurrentUserId();
        return orderService.getMyOrders(userId);
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable UUID id) {
        return orderService.getById(id);
    }

    @PutMapping("/{id}")
    public Order update(@PathVariable UUID id,
                        @RequestBody CreateOrderRequest req) {
        return orderService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        orderService.delete(id);
    }

    /**
     * Spring Security kontextidan joriy login qilgan foydalanuvchining ID-sini olish.
     * Agar hozircha filter qismida ID-ni o'rnatmagan bo'lsangiz, vaqtincha bitta doimiy (static) UUID qo'yib turing,
     * lekin randomUUID() ishlatmang, chunki random har safar har xil ID berib adashib ketadi.
     */
    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            // Agar token hali ulanmagan bo'lsa, test qilish uchun bitta doimiy UUID (pgAdminda mavjud bo'lgan foydalanuvchi ID-si)
            return UUID.fromString("11111111-2222-3333-4444-555555555555");
        }

        // Agar CustomUserDetails ishlatsangiz:
        // return ((CustomUserDetails) auth.getPrincipal()).getId();

        // Agar auth.getName() ichiga to'g'ridan-to'g'ri user ID-sini yozayotgan bo'lsangiz:
        try {
            return UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            // Agar name qismida username (masalan: "umarbek") kelsa, vaqtincha test ID qaytaramiz
            return UUID.fromString("11111111-2222-3333-4444-555555555555");
        }
    }
}