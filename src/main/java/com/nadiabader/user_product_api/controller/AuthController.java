package com.nadiabader.user_product_api.controller;

import com.nadiabader.user_product_api.dto.LoginRequestDTO;
import com.nadiabader.user_product_api.dto.LogoutRequestDTO;
import com.nadiabader.user_product_api.dto.RefreshRequestDTO;
import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.RefreshTokenService;
import com.nadiabader.user_product_api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private JwtService jwtService;
    private RefreshTokenService refreshTokenService;
    private UserService userService;

    public AuthController(JwtService jwtService, RefreshTokenService refreshTokenService, UserService userService){
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequestDTO requestDTO){
        System.out.println("Login");
        String username = requestDTO.getUsername();
        String password = requestDTO.getPassword();

        boolean ok = userService.checkCredentials(username, password);
        if (!ok) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
        User user = userService.getByUsername(requestDTO.getUsername());
        String accessToken = jwtService.generateAccessToken(user.getUsername(), user.getRole().getName(), user.getRole().getAuthorities().stream().map(authority -> authority.getId().getAuthority()).toList(), user.getId());

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken.getToken());

        return ResponseEntity.ok(tokens);
    }


    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody RefreshRequestDTO requestDTO){
        Optional<RefreshToken> storedToken = refreshTokenService.findByToken(requestDTO.getRefreshToken());
        if (storedToken.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid or expired refresh token"));
        if (refreshTokenService.isExpired(storedToken.get())){
            refreshTokenService.delete(storedToken.get());
            return ResponseEntity.badRequest().body(Map.of("error", "Expired refresh token"));
        }
        if (!jwtService.validateToken(requestDTO.getRefreshToken()))
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid token"));
        User user = storedToken.get().getUser();
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);
        refreshTokenService.delete(storedToken.get());
        String newAccessToken = jwtService.generateAccessToken(user.getUsername(), user.getRole().getName(), user.getRole().getAuthorities().stream().map(authority -> authority.getId().getAuthority()).toList(), user.getId());
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", newAccessToken);
        tokens.put("refreshToken", newRefreshToken.getToken());
        return ResponseEntity.ok(tokens);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody RefreshRequestDTO requestDTO){
        String tokenToDelete = requestDTO.getRefreshToken();
        refreshTokenService.findByToken(tokenToDelete).ifPresent(token -> {refreshTokenService.delete(token);});
        return ResponseEntity.ok("Logged out");
    }


}
