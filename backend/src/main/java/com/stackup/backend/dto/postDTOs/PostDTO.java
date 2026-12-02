package com.stackup.backend.dto.postDTOs;

import java.util.Set;

import com.stackup.backend.dto.tagDTOs.TagSkeletonDTO;

public record PostDTO(
    String title,
    String body,
    String code,
    Set<TagSkeletonDTO> tags
) {}
