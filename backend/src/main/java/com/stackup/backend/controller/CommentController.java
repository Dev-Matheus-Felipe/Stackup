package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.entity.AuthUser;
import com.stackup.backend.service.comment.CommentService;
import com.stackup.backend.service.comment.dto.NewCommentDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService){
        this.commentService = commentService;
    }


    @GetMapping("/post/{postId}")
    public ResponseEntity<?> getPostComments(
        @PathVariable("postId") Long id, 
        @RequestParam Integer offset, 
        @RequestParam Integer amount
    ) {

        return commentService.getPostComments(offset, amount, id);
    }


    @PostMapping("/new")
    public ResponseEntity<?> postMethodName(
        @AuthenticationPrincipal AuthUser userDetails,
        @RequestBody NewCommentDTO commentDTO
    ) {

        return commentService.insertNewPost(userDetails.getId(), commentDTO);
    }
    
    
}
