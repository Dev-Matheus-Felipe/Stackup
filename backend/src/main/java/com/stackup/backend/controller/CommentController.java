package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiDataUpdateResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.comment.CommentService;
import com.stackup.backend.service.comment.dto.CommentDTO;
import com.stackup.backend.service.comment.dto.NewCommentDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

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


    // getting comments from a specified post
    @GetMapping("/posts/{postId}")
    public ResponseEntity<ApiDataResponse<List<CommentDTO>>> getPostComments(
        @AuthenticationPrincipal CustomUserDetails authenticationPrincipal,
        @RequestParam(defaultValue = "0") @Min(0) Integer offset, 
        @RequestParam(defaultValue = "5") @Min(1) @Max(10) Integer amount,
        @PathVariable("postId") Long id
    ) {
        ApiDataResponse<List<CommentDTO>> res = commentService.getPostComments(offset, amount, id, authenticationPrincipal.getId());
        return ResponseEntity.ok(res);
    }

    // adding a new comment
    @PostMapping("/posts/{postId}")
    public ResponseEntity<ApiGeneralResponse> postNewComment(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @Valid @RequestBody NewCommentDTO commentDTO,
        @PathVariable("postId") Long postId
    ) {
        ApiGeneralResponse res = commentService.insertNewPost(userDetails.getId(), postId, commentDTO);;
        return ResponseEntity.ok(res);
    }

    // liking or desliking a comment
    @PostMapping("/{id}/like")
    public ResponseEntity<ApiDataUpdateResponse<Boolean>> updateLike(
        @AuthenticationPrincipal CustomUserDetails authenticationPrincipal,
        @PathVariable("id") Long id
    ){
        ApiDataUpdateResponse<Boolean> res = commentService.like(authenticationPrincipal.getId(), id);
        return ResponseEntity.ok(res);
    }
}
