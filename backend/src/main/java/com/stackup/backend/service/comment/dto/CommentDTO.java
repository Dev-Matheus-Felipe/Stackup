package com.stackup.backend.service.comment.dto;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.stackup.backend.entity.Comment;
import com.stackup.backend.service.user.dto.UserOverviewDTO;

public record CommentDTO(
    Long id,
    LocalDate createdAt,
    Set<Long> likedBy,
    String body,
    UserOverviewDTO author
) {

    public static CommentDTO from(Comment c){
        return new CommentDTO(
            c.getId(), 
            c.getCreatedAt(), 
            new HashSet<>(),
            c.getBody(), 

            UserOverviewDTO.from(c.getAuthor())
        );
    }
}
