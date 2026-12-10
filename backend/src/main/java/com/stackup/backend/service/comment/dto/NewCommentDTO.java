package com.stackup.backend.service.comment.dto;

public record NewCommentDTO(
    String body,
    Long postId
) {}
