package com.stackup.backend.service.user.dto;

import com.stackup.backend.entity.User;

public record UserOverviewDTO(
    Long id,
    String username,
    String avatar
) {

    public static UserOverviewDTO from(User user){
        return new UserOverviewDTO(
            user.getId(),
            user.getUsername(),
            user.getAvatar()
        );
    }
}
