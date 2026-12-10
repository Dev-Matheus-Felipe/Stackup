package com.stackup.backend.service.auth.dto;

public record RegisterDTO(
    String name,
    String email,
    String password
) {}
