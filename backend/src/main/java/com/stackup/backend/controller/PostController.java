package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.responses.PostOverviewResponse;
import com.stackup.backend.entity.AuthUser;
import com.stackup.backend.entity.User;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.post.PostService;
import com.stackup.backend.service.post.dto.NewPostDTO;

import java.util.Map;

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
    private final UserRepository userRepository;
    
    public PostController(PostService postService, UserRepository userRepository){
        this.postService = postService;
        this.userRepository = userRepository;
    }

    @GetMapping("/some")
    public ResponseEntity<?> getSomePosts(
        @AuthenticationPrincipal AuthUser userDetails,
        @RequestParam Integer amount, 
        @RequestParam(defaultValue = "0") Integer offset,
        @RequestParam(defaultValue = "false") Boolean tops
    ) {

        PostOverviewResponse res = postService.getXPosts(amount, offset, tops, userDetails.getId());

        return ResponseEntity.ok().body(Map.of(
            "sucess", true, 
            "data", res.posts(), 
            "hasNext", res.hasNext()
        ));
    }

    @PostMapping("/new")
    public ResponseEntity<?> insertPost(
        @AuthenticationPrincipal AuthUser userDetails,
        @RequestBody NewPostDTO postDTO
    ) {
        User user = userRepository
            .findById(userDetails.getId())
            .orElseThrow(() -> new RuntimeException("User not found"));

        return postService.InsertNewPost(postDTO, user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPostData(@PathVariable("id") Long id) {
        return postService.getPost(id);
    }
   
}