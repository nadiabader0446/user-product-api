package com.nadiabader.user_product_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthorityId implements Serializable {
    @Column(name = "role_name", length = 50)
    private String roleName;

    @Column(name = "authority", length = 100)
    private String authority;
}

