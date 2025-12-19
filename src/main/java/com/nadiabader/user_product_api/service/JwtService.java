package com.nadiabader.user_product_api.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {
    private final SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final long accessTokenExpiration = 900000; // 15 minutes (short-lived for security)
    private final long refreshTokenExpiration = 604800000;
    public String generateAccessToken(String username, String role, List<String> authorities, int id){
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("authorities", authorities);
        claims.put("uid", id);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .setSubject(username)
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(String username, int id){
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", id);
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .setSubject(username)
                .signWith(secretKey)
                .compact();
    }

    public String extractUsername(String token){
        return Jwts.parser()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token){
        try{
            Jwts.parser()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;

        }catch (Exception exception){
            return false;
        }
    }
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Jws<Claims> parse(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token);
    }
    public String extractRole(String token) {
        return (String) parse(token).getBody().get("role");
    }

    public List<String> extractAuthorities(String token) {
        Object val = parse(token).getBody().get("authorities");
        return val instanceof List<?> list
                ? list.stream().map(String::valueOf).toList()
                : List.of();
    }

    public Integer extractId(String token){
        return parse(token).getPayload().get("uid", Integer.class);
    }

}
