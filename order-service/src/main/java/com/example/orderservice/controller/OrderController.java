package com.example.orderservice.controller;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.entity.Order;
import com.example.orderservice.security.jwt.JwtProvider;
import com.example.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtProvider jwtProvider;

    // Test

    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request, 1L);
    }

//    @PostMapping
//    public Order createOrder(
//            @RequestBody CreateOrderRequest request,
//            @RequestHeader("Authorization") String authHeader
//    ) {
//
//        String token = authHeader.substring(7);
//
//        Long userId = jwtProvider.getUserId(token);
//
//        return orderService.createOrder(request, userId);
//    }

    @GetMapping("/my")
    public List<Order> getMyOrders(
            @RequestHeader("Authorization") String authHeader
    ) {

        String token = authHeader.substring(7);

        Long userId = jwtProvider.getUserId(token);

        return orderService.getMyOrders(userId);
    }
}
