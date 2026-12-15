package com.stackup.backend.service.post.dto;

import java.time.LocalDate;

public record ProfilePostDTO(
    Long id,
    String title,
    String body,
    LocalDate createdAt,
    Integer responses,
    String type
) {}
