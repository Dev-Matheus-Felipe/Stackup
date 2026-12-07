package com.stackup.backend.dto.postDTOs;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.stackup.backend.dto.userDTOs.UserOverviewDTO;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.enums.CodeType;

public record PostDTO(
    Long id,
    String title,
    String body,
    LocalDate createdAt,
    String code,
    CodeType codeType,
    UserOverviewDTO author,
    Set<Long> likedBy,
    List<String> tags
) {
    
    public static PostDTO from(Post p){
        return new PostDTO(
            p.getId(),
            p.getTitle(),
            p.getBody(),
            p.getCreatedAt(),
            p.getCode(),
            p.getCodeType(),
            UserOverviewDTO.from(p.getAuthor()),
            new HashSet<Long>(),
            
            p.getTags().stream().map(Tag::getName).collect(Collectors.toList())
        );
    }
}
