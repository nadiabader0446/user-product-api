package com.nadiabader.user_product_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Date;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment ID
    private Long id; // Primary key
    @Column(nullable = false, unique = true) // Unique token value
    private String token; // The hashed refresh token (store hashed for security)
    @Column(nullable = false)
    private Instant expiryDate; // Expiration date
    @ManyToOne // Relationship to User entity
    @JoinColumn(name = "user_id", nullable = false) // Foreign key to user
    private User user;

    public RefreshToken(String token, Instant expiryDate, User user) {
        this.token = token;
        this.expiryDate = expiryDate;
        this.user = user;
    }
}
