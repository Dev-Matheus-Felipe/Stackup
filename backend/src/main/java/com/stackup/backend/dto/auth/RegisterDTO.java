package com.stackup.backend.dto.auth;

public record RegisterDTO(
    String name,
    String email,
    String password
) {}
