package com.stackup.backend.service.comment.dto;

import java.time.LocalDate;
import com.stackup.backend.service.user.dto.UserOverviewDTO;

public record CommentDTO(
    Long id,
    LocalDate createdAt,
    Boolean likedBy,
    String body,
    UserOverviewDTO author
) {
}
