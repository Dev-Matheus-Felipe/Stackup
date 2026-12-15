package com.stackup.backend.service.user.dto.profile;

import java.util.List;

import com.stackup.backend.service.comment.dto.ProfileCommentDTO;
import com.stackup.backend.service.post.dto.ProfilePostDTO;
import com.stackup.backend.service.user.dto.UserDTO;

public record UserMainProfileDTO(
    UserDTO user,

    List<ProfilePostDTO> topPosts,
    List<ProfileCommentDTO> topComments,

    ProfileMainInfo totals,
    Long reputation
) {}
