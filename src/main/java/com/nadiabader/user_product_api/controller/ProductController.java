package com.nadiabader.user_product_api.controller;

import com.nadiabader.user_product_api.dto.ProductRequestDTO;
import com.nadiabader.user_product_api.dto.ProductResponseDTO;
import com.nadiabader.user_product_api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {
    ProductService productService;
    public  ProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponseDTO>> getAll(){
        return new ResponseEntity<>(productService.getAll()
                .stream()
                .map(product -> ProductResponseDTO.fromModel(product))
                .toList()
                , HttpStatus.OK);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductResponseDTO> getById(@PathVariable int id){
        return new ResponseEntity<>(ProductResponseDTO.fromModel(productService.getById(id)), HttpStatus.OK);
    }

    @PostMapping("/products")
    public ResponseEntity<String> createProduct(@Valid @RequestBody ProductRequestDTO productRequestDTO){
        return new ResponseEntity<>(productService.createProduct(productRequestDTO), HttpStatus.CREATED);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id){
        return new ResponseEntity<>(productService.deleteById(id), HttpStatus.OK);
    }

    @GetMapping("/users/{id}/products")
    public ResponseEntity<List<ProductResponseDTO>> findByOwner(@PathVariable int id){
        return new ResponseEntity<>(productService.getProductsByUserId(id)
                .stream()
                .map(product -> ProductResponseDTO.fromModel(product))
                .toList()
                , HttpStatus.OK);
    }


}
