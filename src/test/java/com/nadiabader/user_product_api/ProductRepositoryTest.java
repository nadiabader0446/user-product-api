package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.model.Product;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.ProductRepository;
import com.nadiabader.user_product_api.repository.RoleRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
public class ProductRepositoryTest {
    @Autowired
    ProductRepository productRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    RoleRepository roleRepository;
    @BeforeEach
    void setUp(){
        Role role = new Role();
        role.setName("USER");
        roleRepository.save(role);
        User user = new User();
        user.setRole(role);
        //user.setId(1);
        userRepository.save(user);
        Product product1 = new Product();
        //product1.setId(1);
        product1.setName("Laptop");
        product1.setPrice(500.0);
        product1.setOwner(user);
        productRepository.save(product1);

        User user2 = new User();
        user2.setRole(role);
        //user.setId(2);
        userRepository.save(user2);
        Product product2 = new Product();
        //product1.setId(2);
        product2.setName("IPad");
        product2.setPrice(700.0);
        product2.setOwner(user2);
        productRepository.save(product2);

    }

    @DisplayName("Test Product Repo: findByUserId()")
    @Test
    void testFindByUserId(){
        List<Product> result = productRepository.findByOwnerId(1);
        assertNotNull(result);
        assertEquals(1, result.size());
    }


}
