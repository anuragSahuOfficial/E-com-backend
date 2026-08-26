package com.example.E_commerce_Backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @Column(name = "order_id")
    @Getter
    @Setter
    private String orderId;

    @Column(name = "user_id", nullable = false)
    @Getter
    @Setter
    private int userId;

    @Column(name = "total_amount", nullable = false)
    @Getter
    @Setter
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Getter
    @Setter
    private OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Getter
    @Setter
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Getter
    @Setter
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Getter
    @Setter
    private List<OrderItem> orderItems;

    public Order() {
        // TODO Auto-generated constructor stub
    }

    public Order(String orderId, int userId, BigDecimal totalAmount, OrderStatus status , LocalDateTime createdAt ,LocalDateTime updatedAt, List<OrderItem> orderItems) {
        super();
        this.orderId =orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.orderItems = orderItems;
    }

    public Order(int userId, BigDecimal totalAmount, OrderStatus status , LocalDateTime createdAt ,LocalDateTime updatedAt, List<OrderItem> orderItems) {
        super();
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.orderItems = orderItems;
    }
    // Getters and setters

}