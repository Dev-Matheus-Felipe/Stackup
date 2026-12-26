package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiDataUpdateResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.post.PostService;
import com.stackup.backend.service.post.dto.NewPostDTO;
import com.stackup.backend.service.post.dto.PostDTO;
import com.stackup.backend.service.post.dto.PostOverviewDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    
    public PostController(PostService postService){
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<PostOverviewDTO>>> getPosts(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @RequestParam(defaultValue = "5") @Min(1) @Max(50) Integer amount, 
        @RequestParam(defaultValue = "0") @Min(0) Integer offset,
        @RequestParam(defaultValue = "false") Boolean tops
    ) {
        ApiDataResponse<List<PostOverviewDTO>> res = postService.getXPosts(amount, offset, tops, userDetails.getId());
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<ApiGeneralResponse> insertPost(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @Valid @RequestBody NewPostDTO postDTO
    ) {
        ApiGeneralResponse res = postService.insertNewPost(postDTO, userDetails.getId());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/saved")
    public ResponseEntity<ApiDataResponse<List<PostOverviewDTO>>> getSavedPost(
        @AuthenticationPrincipal CustomUserDetails authenticationPrincipal,
        @RequestParam(defaultValue = "3") @Min(1) @Max(50) Integer amount,
        @RequestParam(defaultValue = "0") @Min(0) Integer offset
    ){
        ApiDataResponse<List<PostOverviewDTO>> res = postService.getSavedPosts(amount, offset, authenticationPrincipal.getId());
        return ResponseEntity.ok(res);
    }


    /* 
    @PatchMapping("/{id}")
    public ResponseEntity<ApiDataResponse<List<Long>>> updatePost(
        @AuthenticationPrincipal CustomUserDetails authenticationPrincipal,
        @Valid @RequestBody PostUpdateDTO postUpdateDTO,
        @RequestParam("id") Long id
    ) {
        ApiDataResponse<List<Long>> res = postService.updatePost(authenticationPrincipal.getId(), id, postUpdateDTO);
        return ResponseEntity.ok(res);
    } */
    


    @PostMapping("/{id}/like")
    public ResponseEntity<ApiDataUpdateResponse<Set<Long>>> updateLike(
        @AuthenticationPrincipal CustomUserDetails authenticationPrincipal,
        @PathVariable("id") Long id
    ) {
        ApiDataUpdateResponse<Set<Long>> res = postService.like(authenticationPrincipal.getId(), id);
        return ResponseEntity.ok(res);
    }
    
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<PostDTO>> getUniquePost(@PathVariable("id") Long id) {
        ApiDataResponse<PostDTO> res = postService.getPost(id);
        return ResponseEntity.ok(res);
    }
   
}