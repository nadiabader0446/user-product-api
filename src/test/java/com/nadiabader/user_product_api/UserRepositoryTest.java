package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.RoleRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class UserRepositoryTest {
    @Autowired
    UserRepository userRepository;
    @Autowired
    RoleRepository roleRepository;

    @BeforeEach
    void setUp(){
        User user = new User();
        Role role = new Role();
        role.setName("USER");
        roleRepository.save(role);
        user.setUsername("Nadia");
        user.setPassword("123456");
        user.setEmail("nadia@gmail.com");
        user.setRole(role);
        userRepository.save(user);

    }

    @Test
    void testFindByEmailUserExists(){

        Optional<User> foundUser = userRepository.findByEmail("nadia@gmail.com");
        assertTrue(foundUser.isPresent());
        assertEquals("Nadia", foundUser.get().getUsername());
    }

    @Test
    void testFindByUsername(){

        Optional<User> foundUser = userRepository.findByUsername("Nadia");
        assertTrue(foundUser.isPresent());
        assertEquals("nadia@gmail.com", foundUser.get().getEmail());

    }
}
