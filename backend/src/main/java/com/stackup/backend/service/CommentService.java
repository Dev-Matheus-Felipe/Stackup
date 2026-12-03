package com.stackup.backend.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.commetDTOs.CommentDTO;
import com.stackup.backend.entity.Comment;
import com.stackup.backend.repository.CommentRepository;

@Service 
public class CommentService {

    public final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository){
        this.commentRepository = commentRepository;
    }

    // Get all Comments of a Post
    public ResponseEntity<?> getPostComments(Integer offset, Integer amount, Long postId){
        
        // Define pageable params
        Pageable pageable = PageRequest.of(offset, amount,
            Sort.by(Comment::getCreatedAt).descending().and(Sort.by(Comment::getId).descending()));

        // Search for the comments and formate them
        Slice<Comment> comments = commentRepository.findAllByPostId(postId, pageable);

        List<CommentDTO> validComments = comments.getContent()
            .stream().map(CommentDTO::from).collect(Collectors.toList());

        return ResponseEntity.ok().body(Map.of(
            "success", true,
            "comments", validComments,
            "hasNext", comments.hasNext() 
        ));
    }

}
