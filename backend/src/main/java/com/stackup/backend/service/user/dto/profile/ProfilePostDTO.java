package com.stackup.backend.service.user.dto.profile;

import java.time.LocalDate;

public record ProfilePostDTO(
    Long id,
    String title,
    String body,
    LocalDate createdAt,
    Integer responses,
    String type
) {}
