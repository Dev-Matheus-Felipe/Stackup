package com.stackup.backend.service.user.dto.profile;

public record ProfileMainInfo(
    Integer PostsCount,
    Long CommentsCount,

    Long PostsLikes,
    Long CommentsLikes
) {}
