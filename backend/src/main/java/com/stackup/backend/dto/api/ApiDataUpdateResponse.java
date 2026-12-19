package com.stackup.backend.dto.api;

public record ApiDataUpdateResponse<T>(
    Boolean ok, 
    T data,
    String message
) {
    public ApiDataUpdateResponse(T data, String message){
        this(true, data, message);
    }

    public ApiDataUpdateResponse(String message){
        this(true, null, message);
    }

    public ApiDataUpdateResponse(T data){
        this(true, data, null);
    }
}

