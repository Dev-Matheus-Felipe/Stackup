package com.stackup.backend.service.post.dto;

import java.time.LocalDate;
import java.util.Set;

import com.stackup.backend.entity.Post;
import com.stackup.backend.service.user.dto.UserOverviewDTO;

public record PostOverviewDTO(
    Long id,
    String title,
    String body,
    LocalDate createdAt,
    UserOverviewDTO author,
    
    Set<String> tags,

    Integer commentsCount,
    Integer likes,
    boolean iLiked
){

    public static PostOverviewDTO build(
        Post p, 
        Integer commentsCount, 
        Integer likedBy,
        Set<String> tags,
        boolean iLiked
    ){

        return new PostOverviewDTO(
            p.getId(),
            p.getTitle(),
            p.getBody(),
            p.getCreatedAt(),

            UserOverviewDTO.from(p.getAuthor()),
            
            tags,
            commentsCount,
            likedBy,
            iLiked
        );
    }

    public PostOverviewDTO withTags(Set<String> tags) {
        return new PostOverviewDTO(
            id, title, body, createdAt, author, tags,
            commentsCount, likes, iLiked
        );
    }
}
