package com.nadiabader.user_product_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Validated
@Table(name = "app_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "username")
    private String username;


    @Column(name = "email")
    private String email;



    @Column(name = "password")
    private String password;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role", nullable = false)
    private Role role;

    @Setter(AccessLevel.NONE)
    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "updated_at")
    @Setter(AccessLevel.NONE)
    private LocalDate updatedAt;
    @OneToMany(mappedBy = "owner", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    public User(String username, String email, String password, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        //this.role.setName(role);
    }

    @PrePersist
    public void setCreatedAndUpdatedAt(){
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();

    }

    @PreUpdate
    public void setUpdatedAt(){
        updatedAt = LocalDate.now();
    }

    public void addProduct(Product product){
        products.add(product);
        product.setOwner(this);
    }
    public void removeProduct(Product product){
        products.remove(product);
        product.setOwner(null);
    }
}
