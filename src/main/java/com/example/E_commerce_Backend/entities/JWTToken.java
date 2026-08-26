package com.example.E_commerce_Backend.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "jwt_tokens")
public class JWTToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Specifies that the tokenId will be auto-generated.
    @Getter
    @Setter
    private Integer tokenId; // Stores the unique identifier for each token.

    @Getter
    @Setter
    @ManyToOne // Establishes a Many-to-one relationship with the User entity.
    @JoinColumn(name = "user_id", nullable = false) // Links the token to a specific user in the Users table.
    private User user; // Represents the user associated with the token.

    @Getter
    @Setter
    @Column(nullable = false) // Ensures that the token cannot be null.
    private String token; // Stores the JWT token string.

    @Getter
    @Setter
    @Column(nullable = false) // Ensures that the expiration time cannot be null.
    private LocalDateTime expiresAt; // Stores the expiration time of the token.

    public JWTToken(Integer tokenId, User user, String token, LocalDateTime expiresAt) {
        super();
        this.tokenId = tokenId;
        this.user = user;
        this.token = token;
        this.expiresAt = expiresAt;
    }

    public JWTToken(User user, String token, LocalDateTime expiresAt) {
        super();
        this.user = user;
        this.token = token;
        this.expiresAt = expiresAt;
    }
    public JWTToken(){

    }

}

