package com.nadiabader.user_product_api.dto;



import com.nadiabader.user_product_api.model.Product;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@NoArgsConstructor
@Getter
@Setter
public class ProductResponseDTO {

    private Integer id;
    private String name;
    private String description;
    private Double price;
    private Integer ownerId;
    private LocalDate createdAt;

    public static ProductResponseDTO fromModel(Product product){
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.id = product.getId();
        productResponseDTO.name = product.getName();
        productResponseDTO.description = product.getDescription();
        productResponseDTO.price = product.getPrice();
        productResponseDTO.ownerId = product.getOwner() != null ? product.getOwner().getId() : null;
        productResponseDTO.createdAt = product.getCreatedAt();
        return productResponseDTO;

    }


}
