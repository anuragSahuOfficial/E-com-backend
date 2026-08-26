package com.example.E_commerce_Backend.entities;

import com.example.E_commerce_Backend.entities.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;




@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Integer productId;

    @Column(nullable = false)
    @Getter
    @Setter
    private String name;

    @Column(columnDefinition = "TEXT")
    @Setter
    @Getter
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    @Setter
    @Getter
    private BigDecimal price;

    @Column(nullable = false)
    @Getter
    @Setter
    private Integer stock;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @Getter
    @Setter
    private Category category; // Assuming a Category entity exists

    @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    @Setter
    @Getter
    private LocalDateTime createdAt;

    @Column(nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    @Getter
    @Setter
    private LocalDateTime updatedAt;

    public Product() {
    }

    public Product(Integer productId, String name, String description, BigDecimal price, Integer stock, Category category, LocalDateTime createdAt, LocalDateTime updatedAt) {
        super();
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Product(String name, String description, BigDecimal price, Integer stock, Category category,LocalDateTime createdAt, LocalDateTime updatedAt) {
        super();
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}