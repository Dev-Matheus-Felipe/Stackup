package com.stackup.backend.dto.userDTOs.profile;

import java.time.LocalDate;

public record ProfileCommentDTO(
    Long id,
    String body,
    LocalDate createdAt,
    Integer likes,
    String type
) {}
