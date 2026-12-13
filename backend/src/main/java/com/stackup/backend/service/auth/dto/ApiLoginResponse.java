package com.stackup.backend.service.auth.dto;

import com.stackup.backend.enums.TokenType;

public record ApiLoginResponse(
    boolean ok, 
    String message, 
    String token,
    TokenType tokenType
) {

    public ApiLoginResponse(String message, String token, TokenType tokenType){
       this(true, message, token, tokenType);
    }
}
