package com.stackup.backend.service.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeVerifyDTO(
    @NotBlank(message = "Invalid code!")
    @Size(min = 8, max = 8, message = "Invalid code size!")
    String code
) {}