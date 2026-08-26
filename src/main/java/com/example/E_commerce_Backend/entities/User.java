package com.example.E_commerce_Backend.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users") // In database my table name is users ----- that's why give name.
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    @Setter
    private Integer userId;

    @Column(nullable = false, unique = true) //This is Optional you can also remove it.
    @Getter
    @Setter
    private String username;

    @Column(nullable = false, unique = true)
    @Getter
    @Setter
    private String email;

    @Column(nullable = false)
    @Getter
    @Setter
    private String password;

    @Enumerated(EnumType.STRING) // because it is enum that's why we will use one annotation is called enumerated . --- and that type has two value has string (EnumType.STRING).
    @Column(nullable = false)
    @Getter
    @Setter
    private Role role;

    @Column(nullable = false, updatable = false)
    @Getter
    @Setter
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    @Getter
    @Setter
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Constructors
    public User() {
    }

    public User(Integer userId, String username, String email, String password, Role role) {
        super();
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public User(String username, String email, String password, Role role) {
        super();
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}


