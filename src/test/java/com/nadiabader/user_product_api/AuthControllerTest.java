package com.nadiabader.user_product_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nadiabader.user_product_api.controller.AuthController;
import com.nadiabader.user_product_api.dto.LoginRequestDTO;
import com.nadiabader.user_product_api.dto.RefreshRequestDTO;
import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.RefreshTokenService;
import com.nadiabader.user_product_api.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    RefreshTokenService refreshTokenService;
    @MockitoBean
    UserService userService;

    @Test
    void testSuccessLogin() throws Exception {
        LoginRequestDTO requestDTO = new LoginRequestDTO("Nadia", "Password123");
        when(userService.checkCredentials(requestDTO.getUsername(), requestDTO.getPassword())).thenReturn(true);
        Role role = new Role();
        role.setName("USER");
        role.setAuthorities(List.of());
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("Nadia");
        mockUser.setRole(role);

        when(userService.getByUsername(requestDTO.getUsername())).thenReturn(mockUser);
        when(jwtService.generateAccessToken(mockUser.getUsername(), "USER", List.of(), 1)).thenReturn("fake-access-token");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("fake-refresh-token");
        when(refreshTokenService.createRefreshToken(mockUser)).thenReturn(refreshToken);
        mvc.perform(
                post("/auth/login")
                        .content(objectMapper.writeValueAsString(requestDTO))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", is("fake-access-token")))
                .andExpect(jsonPath("$.refreshToken", is("fake-refresh-token")));


    }
    @Test
    void testFailedLogin() throws Exception{
        LoginRequestDTO requestDTO = new LoginRequestDTO("Nadia", "Password123");
        when(userService.checkCredentials(requestDTO.getUsername(), requestDTO.getPassword())).thenReturn(false);
        mvc.perform(
                        post("/auth/login")
                                .content(objectMapper.writeValueAsString(requestDTO))
                                .contentType(MediaType.APPLICATION_JSON)
                ).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error", is("Invalid username or password")));

    }

    @Test
    void testSuccessRefresh() throws Exception{
        RefreshRequestDTO requestDTO = new RefreshRequestDTO();
        requestDTO.setRefreshToken("fake-refresh-token");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(requestDTO.getRefreshToken());
        User user = new User();
        user.setUsername("Nadia");
        Role role = new Role();
        role.setName("USER");
        user.setRole(role);
        refreshToken.setUser(user);
        when(refreshTokenService.findByToken(requestDTO.getRefreshToken())).thenReturn(Optional.of(refreshToken));
        when(refreshTokenService.isExpired(refreshToken)).thenReturn(false);
        when(jwtService.validateToken(requestDTO.getRefreshToken())).thenReturn(true);
        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setUser(user);
        newRefreshToken.setToken("new-refresh-token");
        when(refreshTokenService.createRefreshToken(user)).thenReturn(newRefreshToken);
        when(jwtService.generateAccessToken(anyString(), anyString(), anyList(), anyInt())).thenReturn("new-fake-access-token");

        mvc
                .perform(
                        post("/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDTO))
                ).andExpect(status().isOk());
        verify(refreshTokenService, times(1)).delete(any());

    }

    @Test
    void testEmptyRefresh() throws Exception{
        RefreshRequestDTO requestDTO = new RefreshRequestDTO();
        requestDTO.setRefreshToken("fake-refresh-token");
        when(refreshTokenService.findByToken(requestDTO.getRefreshToken())).thenReturn(Optional.empty());
        mvc.perform(
                post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid or expired refresh token")));

    }

    @Test
    void testInvalidRefresh() throws Exception{
        RefreshRequestDTO requestDTO = new RefreshRequestDTO();
        requestDTO.setRefreshToken("fake-refresh-token");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(requestDTO.getRefreshToken());
        when(refreshTokenService.findByToken(requestDTO.getRefreshToken())).thenReturn(Optional.of(refreshToken));
        when(refreshTokenService.isExpired(refreshToken)).thenReturn(false);
        when(jwtService.validateToken(requestDTO.getRefreshToken())).thenReturn(false);

        mvc.perform(
                        post("/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDTO))
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid token")));

    }
    @Test
    void testExpiredRefresh() throws Exception{
        RefreshRequestDTO requestDTO = new RefreshRequestDTO();
        requestDTO.setRefreshToken("fake-refresh-token");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(requestDTO.getRefreshToken());
        when(refreshTokenService.findByToken(requestDTO.getRefreshToken())).thenReturn(Optional.of(refreshToken));
        when(refreshTokenService.isExpired(refreshToken)).thenReturn(true);
        mvc.perform(
                        post("/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDTO))
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Expired refresh token")));
        verify(refreshTokenService, times(1)).delete(any());

    }

    @Test
    void testLogout() throws Exception {
        RefreshRequestDTO requestDTO = new RefreshRequestDTO();
        requestDTO.setRefreshToken("fake-refresh-token");
        when(refreshTokenService.findByToken(requestDTO.getRefreshToken())).thenReturn(Optional.of(new RefreshToken()));
        mvc.perform(
                post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO))
        ).andExpect(status().isOk());
        verify(refreshTokenService, times(1)).delete(any());

    }







}
