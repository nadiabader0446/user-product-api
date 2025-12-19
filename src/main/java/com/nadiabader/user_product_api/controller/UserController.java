package com.nadiabader.user_product_api.controller;

import com.nadiabader.user_product_api.dto.*;
import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.service.JwtService;
import com.nadiabader.user_product_api.service.RefreshTokenService;
import com.nadiabader.user_product_api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    UserService userService;
    JwtService jwtService;
    RefreshTokenService refreshTokenService;

    public UserController(UserService userService, JwtService jwtService, RefreshTokenService refreshTokenService){
        this.userService = userService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers(){
        return new ResponseEntity<>(userService.getAll().stream().map(user -> UserResponseDTO.fromModel(user)).toList(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable int id){
        return new ResponseEntity<>(UserResponseDTO.fromModel(userService.getUserById(id)), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequestDTO userRequestDTO){
        if (userService.checkByUsername(userRequestDTO.getUsername())){
            return ResponseEntity.badRequest().body("User with (" + userRequestDTO.getUsername() + ") username already exists");
        }
        if (userService.checkByEmail(userRequestDTO.getEmail())){
            return ResponseEntity.badRequest().body("User with (" + userRequestDTO.getEmail() + ") email already exists");
        }

        return new ResponseEntity<>(UserResponseDTO.fromModel(userService.createUser(userRequestDTO)), HttpStatus.CREATED);
    }
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
//        String username = loginRequestDTO.getUsername();
//        String password = loginRequestDTO.getPassword();
//
//        boolean ok = userService.checkCredentials(username, password);
//        if (!ok) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(Map.of("error", "Invalid username or password"));
//        }
//        User user = userService.getByUsername(username);
//
//        String role = userService.getRoleByUsername(username);
//        List<String> authorities = userService.getAuthoritiesByRole(role);
//        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
//        String token = jwtService.generateAccessToken(username, role, authorities, user.getId());
//        JwtResponseDTO jwt = JwtResponseDTO.builder()
//                .accessToken(token)
//                .token(refreshToken.getToken())
//                .build();
//
//        AuthResponseDTO auth = new AuthResponseDTO(jwt, UserResponseDTO.fromModel(user));
//        return ResponseEntity.ok(auth);
////        ResponseEntity<AuthResponseDTO> response = null;
////        if (userService.checkCredentials(username, password)){
////            UserResponseDTO userResponseDTO = userService.getByUsername(username);
////            String token = jwtService.generateToken(username);
////            AuthResponseDTO authResponseDTO = new AuthResponseDTO(token, userResponseDTO);
////            response = new ResponseEntity<>(authResponseDTO, HttpStatus.OK);
////        }
////        return response;
//
//
//    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@Valid @RequestBody UserRequestDTO userRequestDTO, @PathVariable int id){
        return new ResponseEntity<>(UserResponseDTO.fromModel(userService.updateUser(id, userRequestDTO)), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id){
        return new ResponseEntity<>(userService.deleteById(id), HttpStatus.OK);
    }

}
