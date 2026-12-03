package com.stackup.backend.dto.postDTOs;

import java.util.Set;

import com.stackup.backend.dto.tagDTOs.TagSkeletonDTO;
import com.stackup.backend.enums.CodeType;

public record NewPostDTO(
    String title,
    String body,
    String code,
    CodeType codeType,
    Set<TagSkeletonDTO> tags
) {}
