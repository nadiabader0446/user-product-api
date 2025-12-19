package com.nadiabader.user_product_api.dto;

import com.nadiabader.user_product_api.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;


@Validated
@NoArgsConstructor
@Getter
@Setter
public class UserRequestDTO {
    @NotBlank
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters.")
    @Pattern(regexp = "^\\S+$", message = "Username must not contain spaces or whitespace.")
    private String username;

    @Email
    private String email;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters.")
    private String password;

    private String role;

    public User toModel(){
        return new User(this.username, this.email, this.password, this.role);
    }


}
