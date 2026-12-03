package com.stackup.backend.dto.commetDTOs;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.stackup.backend.dto.userDTOs.UserOverviewDTO;
import com.stackup.backend.entity.Comment;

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
