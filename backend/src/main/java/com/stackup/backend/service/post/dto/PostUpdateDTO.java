package com.stackup.backend.service.post.dto;

import jakarta.validation.constraints.Size;

public record PostUpdateDTO(
    @Size(max = 100, message = "Too big!")
    String title,
    
    @Size(max = 250, message = "Too big!")
    String body,

    Long likedBy
) {

}
