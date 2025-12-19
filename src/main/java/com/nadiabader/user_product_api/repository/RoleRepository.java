package com.nadiabader.user_product_api.repository;

import com.nadiabader.user_product_api.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, String> {
    Object findByName(String user);
}
