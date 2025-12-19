package com.nadiabader.user_product_api.service;

import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
@Service
@Transactional
public class RefreshTokenService {
    private RefreshTokenRepository refreshTokenRepository;
    private JwtService jwtService;
    //private UserRepository userRepository;
    RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtService jwtService){
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        //this.userRepository = userRepository;

    }

    public RefreshToken createRefreshToken(User user){
        String token = jwtService.generateRefreshToken(user.getUsername(), user.getId());
        //String hashToken = encoder.encode(token);
        Instant expiry = Instant.now().plusMillis(604800000);
        RefreshToken refreshToken = new RefreshToken(token, expiry, user);
        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token){
        return refreshTokenRepository.findByToken(token);
    }

    public boolean isExpired(RefreshToken token) {
        return token.getExpiryDate().isBefore(Instant.now()); // Compare with current time
    }

    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user); // Remove all tokens for the user
    }
    public void delete(RefreshToken token) {
        refreshTokenRepository.delete(token);
    }


}
