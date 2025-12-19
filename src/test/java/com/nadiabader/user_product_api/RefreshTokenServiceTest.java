package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.RefreshTokenRepository;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    RefreshTokenRepository repository;
    @Mock
    JwtService service;
    @InjectMocks
    RefreshTokenService refreshTokenService;

    @Test
    void testCreateRefreshToken(){
        Role role = new Role();
        role.setName("USER");
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("Nadia");
        mockUser.setRole(role);

        when(service.generateRefreshToken(mockUser.getUsername(), mockUser.getId())).thenReturn("fake-token");
        when(repository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(mockUser);
        assertNotNull(refreshToken);
        assertEquals("fake-token", refreshToken.getToken());
        verify(repository, times(1)).save(any(RefreshToken.class));

    }

    @Test
    void testFindByToken(){
        String token = "fakeAccessToken";
        Instant expiry = Instant.now().plusMillis(604800000);
        RefreshToken refreshToken = new RefreshToken(token, expiry, new User());

        when(repository.findByToken(token)).thenReturn(Optional.of(refreshToken));
        assertNotNull(refreshTokenService.findByToken(token));

    }
    @Test
    void testIsExpired(){
        String token = "fakeAccessToken";
        Instant expiry = Instant.now().plusMillis(604800000);
        RefreshToken refreshToken = new RefreshToken(token, expiry, new User());
        assertFalse(refreshTokenService.isExpired(refreshToken));
        refreshToken.setExpiryDate(Instant.now().minusMillis(3));
        assertTrue(refreshTokenService.isExpired(refreshToken));

    }

    @Test
    void testDeleteByUser(){
        refreshTokenService.deleteByUser(new User());
        verify(repository, times(1)).deleteByUser(any(User.class));
    }

    @Test
    void testDelete(){
        refreshTokenService.delete(new RefreshToken());
        verify(repository, times(1)).delete(any(RefreshToken.class));
    }




}
