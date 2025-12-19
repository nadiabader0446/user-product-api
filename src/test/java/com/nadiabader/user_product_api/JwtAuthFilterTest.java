package com.nadiabader.user_product_api;


import com.nadiabader.user_product_api.filter.JwtAuthFilter;
import com.nadiabader.user_product_api.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JwtAuthFilterTest {
    @Mock
    JwtService jwtService;
    @Mock
    FilterChain filterChain;
    @InjectMocks
    JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp(){
        SecurityContextHolder.clearContext();

    }

    @Test
    void testWithValidToken() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "Bearer valid_token");
        when(jwtService.extractUsername(anyString())).thenReturn("Nadia");
        when(jwtService.validateToken(anyString())).thenReturn(true);
        when(jwtService.extractRole(anyString())).thenReturn("USER");
        when(jwtService.extractAuthorities(anyString())).thenReturn(List.of("READ_PRIVILEGE"));
        jwtAuthFilter.doFilter(request, response,filterChain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("Nadia", SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testWithInvalidToken() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "Bearer Invalid_token");
        when(jwtService.validateToken(request.getHeader("Authorization").substring(7))).thenReturn(false);
        jwtAuthFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);


    }

    @Test
    void testWithNoHeader() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        jwtAuthFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testHeaderNotStartingWithBearer() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "NotBearer Token123");
        jwtAuthFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
