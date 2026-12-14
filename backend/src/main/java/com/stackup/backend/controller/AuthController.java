package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.entity.AuthUser;
import com.stackup.backend.service.auth.AuthService;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.auth.dto.CodeVerifyDTO;
import com.stackup.backend.service.auth.dto.LoginDTO;
import com.stackup.backend.service.auth.dto.RegisterDTO;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Slf4j
@RestController 
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> Login(@Valid @RequestBody LoginDTO user) {
        ApiLoginResponse res = authService.LoginUser(user);
        return ResponseEntity.ok().body(res);
    }

    @PostMapping("/register")
    public ResponseEntity<?> Register(@Valid @RequestBody RegisterDTO user) { 
        ApiLoginResponse res = authService.RegisterUser(user);    
        return ResponseEntity.ok().body(res);
    }

    @PostMapping("/code-verification")
    public ResponseEntity<?> VerifyCode(
        @Valid @RequestBody CodeVerifyDTO code,
        @AuthenticationPrincipal AuthUser user
    ) {
        ApiLoginResponse res = authService.VerifyUserCode(code.code(), user.getId());
        return ResponseEntity.ok().body(res);
    }
    
    @PostMapping("/new-code")
    public ResponseEntity<?> NewCode(@AuthenticationPrincipal AuthUser user) {
        log.warn("INICIATING");
        String token = authService.getNewCode(user.getUser());

        return ResponseEntity.ok().body(Map.of("ok", true, "token", token, "message", "New code sent."));
    }
    
}