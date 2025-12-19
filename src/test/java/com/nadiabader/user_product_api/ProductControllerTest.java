package com.nadiabader.user_product_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nadiabader.user_product_api.controller.ProductController;
import com.nadiabader.user_product_api.dto.ProductRequestDTO;
import com.nadiabader.user_product_api.model.Product;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.hamcrest.Matchers.*;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    ProductService productService;
    @MockitoBean
    private JwtService jwtService;
    @DisplayName("Test getAll() in ProductController")
    @Test
    void testGetAll() throws Exception {
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);

        Product product2 = new Product();
        product2.setId(2);
        product2.setName("IPad");
        product2.setPrice(700.0);

        List<Product> products = new ArrayList<>();
        products.add(product);
        products.add(product2);

        when(productService.getAll()).thenReturn(products);
        mvc.perform(get("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(jsonPath("$", hasSize(2))).andExpect(status().isOk());
    }

    @DisplayName("Test createProduct() in ProductController")
    @Test
    void testCreateProduct() throws Exception {
        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Laptop");
        requestDTO.setPrice(500.0);
        requestDTO.setOwnerId(1);
        requestDTO.setDescription("Any description here");
        when(productService.createProduct(requestDTO)).thenReturn("Product Created Successfully.");
        mvc.perform(
                post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isCreated());
    }

    @DisplayName("Test deleteProduct() in ProductController")
    @Test
    void testDeleteProduct() throws Exception {
        when(productService.deleteById(anyInt())).thenReturn("Product Deleted Successfully.");
        mvc.perform(
                delete("/api/products/{id}", 1)
        ).andExpect(status().isOk())
                .andExpect(content().string("Product Deleted Successfully."));
    }

    @DisplayName("Test findByOwner() in ProductController")
    @Test
    void testFindByOwner() throws Exception {
        User user = new User();
        user.setId(1);
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);
        product.setOwner(user);

        Product product2 = new Product();
        product2.setId(2);
        product2.setName("IPad");
        product2.setPrice(700.0);
        product2.setOwner(user);

        List<Product> products = new ArrayList<>();
        products.add(product);
        products.add(product2);

        when(productService.getProductsByUserId(1)).thenReturn(products);
        mvc.perform(get("/api/users/1/products")
                //.contentType(MediaType.APPLICATION_JSON)
        ).andExpect(jsonPath("$", hasSize(2))).andExpect(status().isOk());

    }

    @DisplayName("Test getById() in ProductController")
    @Test
    void testGetById() throws Exception {
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setPrice(500.0);
        when(productService.getById(1)).thenReturn(product);
        mvc.perform(
                get("/api/products/{id}", 1)
        ).andExpect(status().isOk());

    }
}
