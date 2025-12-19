package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.dto.ProductRequestDTO;
import com.nadiabader.user_product_api.dto.ProductResponseDTO;
import com.nadiabader.user_product_api.exception.ProductNotFoundException;
import com.nadiabader.user_product_api.exception.UserNotFoundException;
import com.nadiabader.user_product_api.model.Product;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.ProductRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import com.nadiabader.user_product_api.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    ProductRepository productRepository;
    @InjectMocks
    ProductService productService;

    @DisplayName("Test ProductService.getAll()")
    @Test
    void testGetAll(){
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);

        Product product2 = new Product();
        product.setId(2);
        product.setName("IPad");
        product.setPrice(700.0);

        List<Product> products = new ArrayList<>();
        products.add(product);
        products.add(product2);
        when(productRepository.findAll()).thenReturn(products);
        List<Product> result = productService.getAll();
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @DisplayName("Test ProductService.getById()")
    @Test
    void testGetById(){
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);
        when(productRepository.findById(1)).thenReturn(Optional.of(product))
                .thenReturn(Optional.empty());
        assertNotNull(productService.getById(1));
        assertThrows(ProductNotFoundException.class, () -> productService.getById(1));

    }

    @DisplayName("Test ProductService.createProduct()")
    @Test
    void testCreateProduct(){
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("Nadia");
        mockUser.setPassword("Password");
        mockUser.setEmail("nadiabader0446@gmail");

        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Laptop");
        requestDTO.setPrice(500.0);
        requestDTO.setOwnerId(1);
        Product product = requestDTO.toModel(mockUser);

        when(userRepository.findById(1)).thenReturn(Optional.of(mockUser))
                .thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(product);
        assertEquals("Product Created Successfully.", productService.createProduct(requestDTO));
        assertThrows(UserNotFoundException.class, () -> productService.createProduct(requestDTO));
        verify(productRepository, times(1)).save(any(Product.class));


    }

    @DisplayName("Test ProductService.deleteById()")
    @Test
    void testDeleteById(){
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);

        when(productRepository.findById(1)).thenReturn(Optional.of(product))
                .thenReturn(Optional.empty());
        assertEquals("Product Deleted Successfully.", productService.deleteById(1));
        assertThrows(ProductNotFoundException.class, () -> productService.deleteById(1));
        verify(productRepository, times(1)).delete(any(Product.class));
    }

    @DisplayName("Test ProductService.getProductsByUserId()")
    @Test
    void testGetProductsByUserId(){
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);

        Product product2 = new Product();
        product.setId(2);
        product.setName("IPad");
        product.setPrice(700.0);

        List<Product> products = new ArrayList<>();
        products.add(product);
        products.add(product2);

        when(productRepository.findByOwnerId(5)).thenReturn(products);
        List<Product> result = productService.getProductsByUserId(5);
        assertNotNull(result);
        assertEquals(2, result.size());
    }

}
