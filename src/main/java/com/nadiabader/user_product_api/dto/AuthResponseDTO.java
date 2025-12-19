package com.nadiabader.user_product_api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    JwtResponseDTO token;
    UserResponseDTO userResponseDTO;
}
