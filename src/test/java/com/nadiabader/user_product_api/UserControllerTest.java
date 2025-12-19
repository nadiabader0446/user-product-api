package com.nadiabader.user_product_api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nadiabader.user_product_api.controller.UserController;
import com.nadiabader.user_product_api.dto.UserRequestDTO;
import com.nadiabader.user_product_api.dto.UserResponseDTO;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.RefreshTokenService;
import com.nadiabader.user_product_api.service.UserService;
import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    UserService service;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    RefreshTokenService refreshTokenService;

    @Test
    void testGetById() throws Exception {
        User user = new User();
        user.setId(1);
        user.setUsername("Nadia");
        when(service.getUserById(1)).thenReturn(user);

        mvc.perform(
                get("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("Nadia"));

    }

    @Test
    void testCreateUser() throws Exception {
        UserRequestDTO requestDTO = new UserRequestDTO();
        requestDTO.setUsername("Nadia");
        requestDTO.setPassword("Password123");
        requestDTO.setEmail("nadiabader0446@gmail.com");
        requestDTO.setRole("USER");

        when(service.getByUsername("Nadia")).thenReturn(null);
        when(service.getByEmail("nadiabader0446@gmail.com")).thenReturn(null);
        when(service.createUser(Mockito.any(UserRequestDTO.class))).thenReturn(requestDTO.toModel());

        mvc.perform(
                post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isCreated());
    }

    @Test
    void testBadRequest() throws Exception{
        UserRequestDTO requestDTO = new UserRequestDTO();
        requestDTO.setUsername("Nadia");
        requestDTO.setPassword("Password123");
        requestDTO.setEmail("nadiabader0446@gmail.com");
        requestDTO.setRole("USER");

        when(service.getByUsername(Mockito.any(String.class))).thenReturn(null);
        when(service.getByEmail("nadiabader0446@gmail.com")).thenReturn(new User());
        mvc.perform(
                post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isBadRequest());

    }

    @Test
    void testBadRequest2() throws Exception{
        UserRequestDTO requestDTO = new UserRequestDTO();
        requestDTO.setUsername("Nadia");
        requestDTO.setPassword("Password123");
        requestDTO.setEmail("nadiabader0446@gmail.com");
        requestDTO.setRole("USER");

        when(service.getByUsername(Mockito.any(String.class))).thenReturn(new User());
        mvc.perform(
                post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isBadRequest());

    }

    @Test
    void testGetAll() throws Exception {
        List<User> users = new ArrayList<>();
        User user1 = new User();
        user1.setId(1);
        user1.setUsername("Nadia");

        User user2 = new User();
        user1.setId(2);
        user1.setUsername("Ataya");
        users.add(user1);
        users.add(user2);

        when(service.getAll()).thenReturn(users);
        mvc.perform(
                get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

    }

    @Test
    void testDeleteUser() throws Exception {
        mvc.perform(
                delete("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
        verify(service, times(1)).deleteById(1);
    }

}
