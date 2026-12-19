package com.stackup.backend.service.comment.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewCommentDTO(
    @Size(min = 1, max = 250, message = "Invalid size!")
    @NotBlank(message = "Cannot be empty!")
    String body
) {}
