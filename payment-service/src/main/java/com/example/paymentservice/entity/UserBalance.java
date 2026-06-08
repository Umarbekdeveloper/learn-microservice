package com.example.paymentservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "user_balances")
public class UserBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId; // Loyihangizda foydalanuvchi ID si String (UUID) bo'lgani uchun

    private BigDecimal balance;

    // Standart konstruktorlar
    public UserBalance() {}

    public UserBalance(String userId, BigDecimal balance) {
        this.userId = userId;
        this.balance = balance;
    }

    // Getter va Setterlar
    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
