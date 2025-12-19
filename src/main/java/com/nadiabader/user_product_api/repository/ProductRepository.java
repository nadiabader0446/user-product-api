package com.nadiabader.user_product_api.repository;

import com.nadiabader.user_product_api.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByOwnerId(int createdBy);
}
