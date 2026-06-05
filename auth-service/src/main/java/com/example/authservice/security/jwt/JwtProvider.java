package com.example.authservice.security.jwt;

import com.example.authservice.redis.RedisService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtProvider {

    private final RedisService redisService;

    // 1. Environment'dan kelmasa, default xavfsiz va uzun kalit o'rnatiladi
    @Value("${jwt.secret:9a4f2c8d3e1b7f6a5c4d3e2b1a0f9e8d7c6b5a4f3e2d1c0b9a8f7e6d5c4b3a2f}")
    private String secretKeyString;

    @Value("${jwt.access.expiration:3600000}") // 1 soat
    private Long accessTokenExpMilliseconds;

    @Value("${jwt.refresh.expiration:2592000000}") // 30 kun
    private Long refreshTokenExpMilliseconds;

    private Key key;

    // 2. Spring property'larni inject qilib bo'lgach, kalitni 'null' bo'lmasligini kafolatlaydi
    @PostConstruct
    public void init() {
        if (this.secretKeyString == null || this.secretKeyString.isBlank()) {
            log.warn("JWT Secret key topilmadi! Default kalit ishlatilmoqda.");
            this.secretKeyString = "9a4f2c8d3e1b7f6a5c4d3e2b1a0f9e8d7c6b5a4f3e2d1c0b9a8f7e6d5c4b3a2f";
        }
        this.key = Keys.hmacShaKeyFor(this.secretKeyString.getBytes());
    }

    // ===================== GENERATE ACCESS TOKEN =====================
    public String generateAccessToken(String username, Set<String> roles) {
        String tokenId = UUID.randomUUID().toString(); // Logout/Blacklist uchun unikal ID

        return Jwts.builder()
                .setId(tokenId)
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpMilliseconds))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ===================== GENERATE REFRESH TOKEN =====================
    public String generateRefreshToken(String username) {
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpMilliseconds))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ===================== EXTRACT CLAIMS & DATA =====================
    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    @SuppressWarnings("unchecked")
    public Set<String> getRoles(String token) {
        Claims claims = getClaims(token);
        Object rolesObj = claims.get("roles");

        if (rolesObj instanceof List<?> list) {
            return list.stream()
                    .map(Object::toString)
                    .collect(Collectors.toSet());
        }
        return new HashSet<>();
    }

    // ===================== VALIDATE TOKEN =====================
    public boolean validateToken(String token) {
        try {
            // Token muddati va strukturasi to'g'riligini tekshirish
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Redis orqali Blacklist (Logout bo'lgan tokenlar) tekshiruvi
            String tokenId = claims.getId();
            if (tokenId != null && redisService != null) {
                try {
                    String isBlacklisted = redisService.get("token:black:" + tokenId);
                    if (StringUtils.isNotBlank(isBlacklisted)) {
                        log.warn("Token haqiqiy, lekin blacklistga kiritilgan (Logout bo'lgan): {}", tokenId);
                        return false;
                    }
                } catch (Exception e) {
                    // Agarda Redis o'chib qolsa ham dastur qulab tushmaydi, token valid hisoblanadi
                    log.error("Redis bilan bog'lanishda xatolik (Blacklist tekshirilmadi): {}", e.getMessage());
                }
            }

            return true;
        } catch (ExpiredJwtException e) {
            log.error("JWT token muddati tugagan: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("JWT token strukturasi buzilgan: {}", e.getMessage());
        } catch (SignatureException e) {
            log.error("JWT maxfiy kaliti (Signature) noto'g'ri: {}", e.getMessage());
        } catch (IllegalArgumentException | NullPointerException e) {
            log.error("JWT token tahlilida kutilmagan xatolik: {}", e.getMessage());
        }
        return false;
    }
}