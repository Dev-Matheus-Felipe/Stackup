package com.stackup.backend.dto.api;

public record ApiDataResponse<T>(
    Boolean ok, 
    T data,
    Boolean hasNext
) {
    public ApiDataResponse(T data){
       this(true, data, null);
    }

    public ApiDataResponse(T data, Boolean hasNext){
        this(true, data, hasNext);
    }
}