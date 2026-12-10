package com.stackup.backend.service.auth.dto;

public record LoginDTO(
    String email,
    String password
) {}
