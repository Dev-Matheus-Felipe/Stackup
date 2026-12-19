package com.stackup.backend.service.post.dto;

import java.util.Set;

import com.stackup.backend.enums.CodeType;
import com.stackup.backend.service.tag.dto.TagSkeletonDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewPostDTO(
    @Size(min = 10, max = 100, message = "Invalid size!")
    @NotBlank
    String title,

    @Size(min = 15, max = 250, message = "Invalid size!")
    @NotBlank
    String body,

    @Size(max = 1000, message = "Invalid size!")
    String code,

    CodeType codeType,

    @Size(min = 1, max = 3, message = "Invalid size!")
    Set<TagSkeletonDTO> tags
) {}
