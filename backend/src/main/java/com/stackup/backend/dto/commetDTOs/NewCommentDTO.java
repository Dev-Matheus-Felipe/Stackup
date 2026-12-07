package com.stackup.backend.dto.commetDTOs;

public record NewCommentDTO(
    String body,
    Long postId
) {}
