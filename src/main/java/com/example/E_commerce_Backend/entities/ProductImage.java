package com.example.E_commerce_Backend.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "productimages")
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Integer imageId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "product_id", nullable = false)
    @Getter
    @Setter
    private Product product;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Getter
    @Setter
    private String imageUrl;

    public ProductImage() {
    }

    public ProductImage(Integer imageId, Product product, String imageUrl) {
        super();
        this.imageId = imageId;
        this.product = product;
        this.imageUrl = imageUrl;
    }

    public ProductImage(Product product, String imageUrl) {
        super();
        this.product = product;
        this.imageUrl = imageUrl;
    }
}


