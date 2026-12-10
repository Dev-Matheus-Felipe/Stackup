package com.stackup.backend.service.user.dto.profile;

import java.time.LocalDate;

public record ProfileCommentDTO(
    Long id,
    String body,
    LocalDate createdAt,
    Integer likes,
    String type
) {}
