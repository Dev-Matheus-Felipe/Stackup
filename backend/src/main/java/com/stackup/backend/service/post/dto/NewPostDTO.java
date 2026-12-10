package com.stackup.backend.service.post.dto;

import java.util.Set;

import com.stackup.backend.enums.CodeType;
import com.stackup.backend.service.tag.dto.TagSkeletonDTO;

public record NewPostDTO(
    String title,
    String body,
    String code,
    CodeType codeType,
    Set<TagSkeletonDTO> tags
) {}
