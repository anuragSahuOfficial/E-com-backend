package com.example.E_commerce_Backend.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Integer categoryId;

    @Column(nullable = false, unique = true)
    @Getter
    @Setter
    private String categoryName;

    // --- Constructors ---

    // Default constructor (required by JPA)
    public Category() {}

    public Category(Integer categoryId,String categoryName) {
        super();
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Category(String categoryName) {
        super();
        this.categoryName = categoryName;
    }

}


