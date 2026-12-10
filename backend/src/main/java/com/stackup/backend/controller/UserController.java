package com.stackup.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.entity.AuthUser;
import com.stackup.backend.service.user.UserService;

import org.springframework.web.bind.annotation.GetMapping;



@RestController 
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }


    @GetMapping("/my-profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal AuthUser userDetails){
        return userService.getProfileData(userDetails.getId());
    }

    
}
