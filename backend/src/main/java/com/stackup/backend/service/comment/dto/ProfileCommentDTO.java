package com.stackup.backend.service.comment.dto;

import java.time.LocalDate;

public record ProfileCommentDTO(
    Long id,
    String body,
    LocalDate createdAt,
    Integer likes,
    String type
) {}
