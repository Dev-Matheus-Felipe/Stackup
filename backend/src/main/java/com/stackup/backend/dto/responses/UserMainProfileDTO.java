package com.stackup.backend.dto.responses;

import java.util.List;

import com.stackup.backend.service.user.dto.profile.ProfileCommentDTO;
import com.stackup.backend.service.user.dto.profile.ProfileMainInfo;
import com.stackup.backend.service.user.dto.profile.ProfilePostDTO;
import com.stackup.backend.service.user.dto.UserDTO;

public record UserMainProfileDTO(
    UserDTO user,

    List<ProfilePostDTO> topPosts,
    List<ProfileCommentDTO> topComments,

    ProfileMainInfo totals,
    Long reputation
) {}
