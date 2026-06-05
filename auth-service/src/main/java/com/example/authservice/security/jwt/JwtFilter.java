package com.example.authservice.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. So'rov headeridan Authorization qismini olamiz
        String authHeader = request.getHeader("Authorization");

        // 2. AGAR TOKEN BO'LMASA yoki "Bearer " bilan boshlanmasa - TO'XTATAMIZ!
        // Uni getClaims() ga yubormasdan, shunchaki keyingi filterga o'tkazib yuboramiz.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return; // Metoddan chiqib ketamiz
        }

        // 3. Agar token bo'lsa, "Bearer " so'zini qirqib olamiz
        String token = authHeader.substring(7);

        try {
            // Tokenni tekshiramiz (getClaims yoki validateToken shu yerda bo'lishi kerak)
            if (jwtProvider.validateToken(token)) {
                String username = jwtProvider.getUsername(token);

                // Bu yerda sizda SecurityContextHolder-ga UserDetails qo'yish kodi bo'ladi...
                // Masalan: UsernamePasswordAuthenticationToken authToken = ...
                // SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            // Token noto'g'ri bo'lsa, filtrni portlatmaymiz, shunchaki xato log yozamiz
            logger.error("JWT validation failed: " + e.getMessage());
        }

        // Har qanday holatda ham zanjirni davom ettiramiz
        filterChain.doFilter(request, response);
    }
}