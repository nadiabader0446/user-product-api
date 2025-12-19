package com.nadiabader.user_product_api.repository;

import com.nadiabader.user_product_api.model.RefreshToken;
import com.nadiabader.user_product_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer> {
    Optional<RefreshToken> findByToken(String hashedToken);

    void deleteByUser(User user);
}
