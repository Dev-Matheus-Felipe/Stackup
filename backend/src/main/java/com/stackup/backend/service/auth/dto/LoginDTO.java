package com.stackup.backend.service.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginDTO(
    @Email
    @Size(max = 250, message = "Invalid size!")
    @NotBlank(message = "Invalid email!")
    String email,

    @NotBlank(message = "Invalid email!")
    @Size(min = 8, max = 250, message= "Invalid size!")
    String password,

    Boolean rememberMe
    
) {
    public LoginDTO {
        email = email == null ? null : email.trim();
        password = password == null ? null : password.trim();
        rememberMe = rememberMe == null ? false : rememberMe;
    }
}
