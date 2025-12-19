package com.nadiabader.user_product_api.dto;

import com.nadiabader.user_product_api.model.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
public class UserResponseDTO {
    private int id;
    private String username;
    private String email;

    @Setter(AccessLevel.PRIVATE)
    private LocalDate createdAt;
    @Setter(AccessLevel.PRIVATE)
    private LocalDate updatedAt;

    public static UserResponseDTO fromModel(User user){
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(user.getId());
        userResponseDTO.setUsername(user.getUsername());
        userResponseDTO.setEmail(user.getEmail());
        userResponseDTO.setCreatedAt(user.getCreatedAt());
        userResponseDTO.setUpdatedAt(user.getUpdatedAt());

        return userResponseDTO;
    }


}
