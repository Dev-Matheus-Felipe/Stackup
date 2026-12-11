package com.stackup.backend.service.auth.dto;

public record ApiLoginResponse(boolean success, String message, String token) {}
