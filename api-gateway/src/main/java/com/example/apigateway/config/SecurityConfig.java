package com.example.apigateway.config; // o'zingizning package nomingizni yozing

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(csrf -> csrf.disable()) // CSRF ni o'chiramiz
                .authorizeExchange(exchanges -> exchanges
                        // 🔓 Swagger va API Docs yo'llariga hammaga ruxsat beramiz
                        .pathMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/webjars/**").permitAll()
                        // 🔓 Ichki mikroservislarning hujjatlariga ham ruxsat beramiz
                        .pathMatchers("/v3/api-docs/auth", "/v3/api-docs/order", "/v3/api-docs/inventory").permitAll()
                        // Qolgan barcha API so'rovlarini hozircha ochiq qoldiramiz yoki token talab qilamiz
                        .anyExchange().permitAll()
                );

        return http.build();
    }
}