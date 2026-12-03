package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.service.CommentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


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
    
}
