package com.nadiabader.user_product_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nadiabader.user_product_api.dto.UserRequestDTO;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.repository.RoleRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
public class UserProductIntegrationTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    RoleRepository roleRepository;

    @BeforeEach
    void setup(){
        Role role = new Role();
        role.setName("USER");
        roleRepository.save(role);
    }

    @Test
    void testCreateUser() throws Exception {
        UserRequestDTO requestDTO = new UserRequestDTO();
        requestDTO.setUsername("NadiaBader");
        requestDTO.setEmail("nadiabader0446@gmail.com");
        requestDTO.setPassword("Password123");
        requestDTO.setRole("USER");

        mvc.perform(
                post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isCreated());
    }

}
