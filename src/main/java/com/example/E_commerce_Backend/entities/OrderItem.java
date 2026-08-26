package com.example.E_commerce_Backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @Getter
    @Setter
    private Order order;

    @Column(name = "product_id", nullable = false)
    @Getter
    @Setter
    private int productId;

    @Column(name = "quantity", nullable = false)
    @Getter
    @Setter
    private int quantity;

    @Column(name = "price_per_unit", nullable = false)
    @Getter
    @Setter
    private BigDecimal pricePerUnit;

    @Column(name = "total_price", nullable = false)
    @Getter
    @Setter
    private BigDecimal totalPrice;

    public OrderItem() {
        // TODO Auto-generated constructor stub
    }

    public OrderItem(int id, Order order, int productId, int quantity, BigDecimal pricePerUnit, BigDecimal totalPrice) {
        super();
        this.id=id;
        this.order=order;
        this.productId=productId;
        this.quantity=quantity;
        this.pricePerUnit=pricePerUnit;
        this.totalPrice=totalPrice;

    }

    public OrderItem(Order order, int productId, int quantity, BigDecimal pricePerUnit, BigDecimal totalPrice) {
        super();
        this.order=order;
        this.productId=productId;
        this.quantity=quantity;
        this.pricePerUnit=pricePerUnit;
        this.totalPrice=totalPrice;
    }

    // Getters and setters
}
