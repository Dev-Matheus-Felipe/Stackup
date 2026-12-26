package com.stackup.backend.service.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
    @NotBlank(message = "Invalid name!")
    @Size(min = 1, max = 50, message="Invalid size!")
    String name,

    @Email
    @Size(max = 250, message = "Invalid size!")
    @NotBlank(message = "Invalid email!")
    String email,

    @NotBlank(message = "Invalid email!")
    @Size(min = 8, max = 250, message= "Invalid size!")
    String password,

    Boolean rememberMe
) {
    public RegisterDTO {
        name = name == null ? null : name.trim();
        email = email == null ? null : email.trim();
        password = password == null ? null : password.trim();
        rememberMe = rememberMe == null ? false : rememberMe;
    }
}
