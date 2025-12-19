package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.service.JwtService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {
    JwtService service = new JwtService();

    @Test
    void testGenerateToken(){
        String username = "Nadia";
        int id = 1;
        String role = "USER";
        List<String> authorities = new ArrayList<>();

        String token = service.generateAccessToken(username, role, authorities, id);
        assertNotNull(token);
        assertEquals(username, service.extractUsername(token));
        assertEquals(id, service.extractId(token));
        assertEquals(role, service.extractRole(token));
        assertEquals(authorities, service.extractAuthorities(token));
        assertTrue(service.validateToken(token));
    }

    @Test
    void testFakeToken(){
        String username = "Nadia";
        int id = 1;
        String role = "USER";
        List<String> authorities = new ArrayList<>();

        String token = service.generateAccessToken(username, role, authorities, id) + "x";
        assertFalse(service.validateToken(token));
        assertThrows(Exception.class, () -> service.extractUsername(token));

    }
    @Test
    void refreshToken(){
        String username = "Nadia";
        int id = 1;
        String token = service.generateRefreshToken(username, id);
        assertNotNull(token);
        assertEquals(username, service.extractUsername(token));
        assertEquals(id, service.extractId(token));
        assertThrows(Exception.class, () -> service.extractUsername(token+"x"));
    }

    @Test
    void testParseClaims(){
        String username = "Nadia";
        int id = 1;
        String role = "USER";
        List<String> authorities = new ArrayList<>();

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("authorities", authorities);
        claims.put("uid", id);
        String token = service.generateAccessToken(username, role, authorities, id);

        assertEquals(claims.get("role"), service.parseClaims(token).get("role"));
        assertEquals(claims.get("authorities"), service.parseClaims(token).get("authorities"));
        assertEquals(claims.get("uid"), service.parseClaims(token).get("uid"));



    }

    @Test
    void testExtractAuthoritiesAssumingNull(){
        String username = "Nadia";
        int id = 1;
        String role = "USER";
        List<String> authorities = null;
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("authorities", authorities);
        claims.put("uid", id);
        String token = service.generateAccessToken(username, role, authorities, id);
        assertEquals(List.of(), service.extractAuthorities(token));

    }
}
