package com.nadiabader.user_product_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "authority")
@Getter
@Setter
@NoArgsConstructor
public class Authority {

    @EmbeddedId
    private AuthorityId id;

    @MapsId("roleName") // يربط جزء role_name من المفتاح المركّب بالكيان Role
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_name", nullable = false)
    private Role role;

    // مُنشئ مساعد
    public Authority(Role role, String authorityValue) {
        this.role = role;
        this.id = new AuthorityId(role.getName(), authorityValue);
    }
}

