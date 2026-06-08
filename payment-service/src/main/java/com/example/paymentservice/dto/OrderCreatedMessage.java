package com.example.paymentservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data // Getter, Setter, toString, hashCode va equals'larni avtomat yaratadi
@NoArgsConstructor // BO'SH KONSTRUKTOR (Jackson uchun eng muhimi!)
@AllArgsConstructor // Hamma argumentli konstruktor
@JsonIgnoreProperties(ignoreUnknown = true) // Agar JSONda qo'shimcha maydonlar bo'lsa, xato bermaydi
public class OrderCreatedMessage {
    private String orderId;
    private String userId;
    private BigDecimal totalAmount;
}