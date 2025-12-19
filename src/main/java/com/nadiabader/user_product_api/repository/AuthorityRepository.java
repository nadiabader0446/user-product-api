package com.nadiabader.user_product_api.repository;

import com.nadiabader.user_product_api.model.Authority;
import com.nadiabader.user_product_api.model.AuthorityId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, AuthorityId> {
    List<Authority> findByRole_Name(String roleName);
}
