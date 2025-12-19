package com.nadiabader.user_product_api.repository;

import com.nadiabader.user_product_api.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);


    Page<User> findAll( Pageable pageabl);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);


}
