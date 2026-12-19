package com.stackup.backend.dto.api;

public record ApiGeneralResponse(
    Boolean ok,
    String message
) {
    public ApiGeneralResponse(String message){
        this(true, message);
    }
}
