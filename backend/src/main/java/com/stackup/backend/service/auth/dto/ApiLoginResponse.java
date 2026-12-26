package com.stackup.backend.service.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.stackup.backend.enums.TokenType;

public record ApiLoginResponse(
    boolean ok, 
    String message, 
    String acess_token,
    TokenType tokenType,

    @JsonIgnore
    String refreshToken
) {

    public ApiLoginResponse(String message, String acess_token, TokenType tokenType, String refreshToken){
       this(true, message, acess_token, tokenType, refreshToken);
    }

    public ApiLoginResponse(String message, String acess_token, TokenType tokenType){
       this(true, message, acess_token, tokenType, null);
    }

    public static ApiLoginResponse from(ApiLoginResponse apiLoginResponse, String refresh_token){
        return new ApiLoginResponse(
            true, 
            apiLoginResponse.message(), 
            apiLoginResponse.acess_token(), 
            apiLoginResponse.tokenType(), 
            refresh_token
        );
    }
}
