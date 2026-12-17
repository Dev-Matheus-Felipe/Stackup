package com.stackup.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.user.UserService;
import com.stackup.backend.service.user.dto.profile.UserMainProfileDTO;

import org.springframework.web.bind.annotation.GetMapping;

@RestController 
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }


    @GetMapping("/my-profile")
    public ResponseEntity<ApiDataResponse<UserMainProfileDTO>> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails){
        ApiDataResponse<UserMainProfileDTO> res = userService.getProfileData(userDetails.getId());
        return ResponseEntity.ok(res);
    }
}
