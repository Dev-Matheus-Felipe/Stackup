package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.service.auth.AuthService;
import com.stackup.backend.service.auth.dto.ApiLoginResponse;
import com.stackup.backend.service.auth.dto.CodeVerifyDTO;
import com.stackup.backend.service.auth.dto.LoginDTO;
import com.stackup.backend.service.auth.dto.RegisterDTO;
import com.stackup.backend.service.token.dto.TokenDTO;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<ApiLoginResponse> Login(@Valid @RequestBody LoginDTO user) {
        ApiLoginResponse res = authService.LoginUser(user);

        if(res.refreshToken() != null){
            return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, res.refreshToken())
                .body(res);
        }

        return ResponseEntity.ok(res);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiLoginResponse> Register(@Valid @RequestBody RegisterDTO user) { 
        ApiLoginResponse res = authService.RegisterUser(user);    
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(res);
    }

    @PostMapping("/code-verification")
    public ResponseEntity<ApiLoginResponse> VerifyCode(
        @Valid @RequestBody CodeVerifyDTO code,
        @AuthenticationPrincipal CustomUserDetails user
    ) {
        ApiLoginResponse res = authService.VerifyUserCode(code.code(), user.getId());

        if(res.refreshToken() != null){
            return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, res.refreshToken())
                .body(res);
        }
        
        return ResponseEntity.ok(res);
    }
    
    @PostMapping("/new-code")
    public ResponseEntity<ApiLoginResponse> NewCode(@AuthenticationPrincipal CustomUserDetails user) {
        ApiLoginResponse res = authService.getNewCode(user.getUser());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenDTO> getNewRefreshToken(){
        String access_token = authService.getAnotherAcesstoken();
        return  ResponseEntity.ok(new TokenDTO(access_token));
    }
    
}