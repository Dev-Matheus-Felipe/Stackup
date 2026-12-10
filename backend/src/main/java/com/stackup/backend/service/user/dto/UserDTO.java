package com.stackup.backend.service.user.dto;

import java.time.LocalDate;

import com.stackup.backend.entity.User;

public record UserDTO(
    Long id,
    String name,
    String username,
    String email,
    String portfolio_url,
    String bio,
    LocalDate createdAt,
    String avatar
) {
    public static UserDTO from(User u){
        return  new UserDTO(
            u.getId(),
            u.getName(),
            u.getUsername(),
            u.getEmail(),
            u.getPortfolio_url(),
            u.getBio(),
            u.getCreatedAt(),
            u.getAvatar()
        );
    }
}
