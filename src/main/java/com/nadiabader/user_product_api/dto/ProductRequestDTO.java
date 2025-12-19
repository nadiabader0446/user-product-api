package com.nadiabader.user_product_api.dto;


import com.nadiabader.user_product_api.model.Product;
import com.nadiabader.user_product_api.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductRequestDTO {
    @NotBlank
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters.")
    private String name;

    @NotBlank
    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters.\"")
    private String description;

    @NotNull
    @Positive(message = "Price must be greater than 0.")
    private Double price;

    @NotNull
    @Positive(message = "ownerId must be a positive number.")
    private Integer ownerId;

    public Product toModel(User owner){
        return new Product(this.getName(), this.getDescription(), this.getPrice(), owner);
    }
}
