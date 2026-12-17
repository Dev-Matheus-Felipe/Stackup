package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.comment.CommentService;
import com.stackup.backend.service.comment.dto.CommentDTO;
import com.stackup.backend.service.comment.dto.NewCommentDTO;

import jakarta.validation.Valid;

import java.util.List;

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
    public ResponseEntity<ApiDataResponse<List<CommentDTO>>> getPostComments(
        @PathVariable("postId") Long id, 
        @RequestParam Integer offset, 
        @RequestParam Integer amount
    ) {
        ApiDataResponse<List<CommentDTO>> res = commentService.getPostComments(offset, amount, id);
        return ResponseEntity.ok(res);
    }


    @PostMapping("/new")
    public ResponseEntity<ApiGeneralResponse> insertNewComment(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @Valid @RequestBody NewCommentDTO commentDTO
    ) {
        ApiGeneralResponse res = commentService.insertNewPost(userDetails.getId(), commentDTO);;
        return ResponseEntity.ok(res);
    }
    
    
}
