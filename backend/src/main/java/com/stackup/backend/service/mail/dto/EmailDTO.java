package com.stackup.backend.service.mail.dto;

import java.time.LocalDateTime;

import com.stackup.backend.entity.User;

public record EmailDTO(
    User user,
    Long verificationId,
    String code,
    LocalDateTime expiresAt
) {}
