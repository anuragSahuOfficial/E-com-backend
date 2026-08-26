package com.example.E_commerce_Backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private int id;

    @JoinColumn(name = "user_id")
    @ManyToOne
    @Getter
    @Setter
    private User user;

    @ManyToOne
    @JoinColumn(name = "product_id")
    @Getter
    @Setter
    private Product product;

    @Getter
    @Setter
    int quantity;

    public CartItem() {
    }

    public CartItem(int id, User user, Product product,int quantity){
        super();
        this.id = id;
        this.user = user;
        this.product = product;
        this.quantity = quantity;
    }

    public CartItem(User user, Product product, int quantity){
        super();
        this.user = user;
        this.product = product;
        this.quantity = quantity;
    }
}

