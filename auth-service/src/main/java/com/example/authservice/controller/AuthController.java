package com.example.authservice.controller;

import com.example.authservice.dto.request.*;
import com.example.authservice.dto.response.AuthResponse;
import com.example.authservice.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest dto) {
        authService.register(dto);
        return "User registered";
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest dto) {
        return authService.login(dto);
    }

    @PostMapping("/logout")
    public String logout(@RequestHeader("Authorization") String token) {
//        authService.logout(token.substring(7));
        // TODO User logout qilganda uning jti sini redis cachega saqlash kerak, ttl i jwt tokenning qolgan vaqti bilan bir xil
        //
        return "Logged out";
    }

    @PostMapping("/refresh")
    public String refresh(@RequestBody String refreshToken) {
        // TODO refresh tokenni jti si ni olib, redisdan check qilish kerak, jti
        // TODO redisTemplate.get("token::black::refreshToken.getJti()"), agar bo'lsa exception qaytarish
        // TODO JWTPROVIDER refresh tokenni parse qilib subjectidagi jti ni olish jwtProvider.getUsername()
//        return authService.refresh(refreshToken);
        return null;

    }
}