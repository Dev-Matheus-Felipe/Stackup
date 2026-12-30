package com.stackup.backend.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiException> handleApiException(RuntimeException ex, HttpServletRequest request) {

        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(), 
            HttpStatus.BAD_REQUEST.getReasonPhrase(), 
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(exceptionResponse);
    }
    

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiException> handleValidation( HandlerMethodValidationException ex, HttpServletRequest request){
        ApiException exception = new ApiException(LocalDateTime.now(), 
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            "Invalid query parameters",
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(exception);
    }


    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiException> handleNotFoundException(ResourceNotFoundException ex, HttpServletRequest request){

        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(),
            HttpStatus.NOT_FOUND.value(),
            HttpStatus.NOT_FOUND.getReasonPhrase(),
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(exceptionResponse);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiException> handleDuplicateException(DuplicateResourceException ex, HttpServletRequest request){

        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(), 
            HttpStatus.CONFLICT.value(), 
            HttpStatus.CONFLICT.getReasonPhrase(),
            ex.getMessage(), 
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(exceptionResponse);
    }

    @ExceptionHandler(UnauthorizedResourceException.class)
    public ResponseEntity<ApiException> handleUnauthorizedException(UnauthorizedResourceException ex, HttpServletRequest request){
        
        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(), 
            HttpStatus.UNAUTHORIZED.value(), 
            HttpStatus.UNAUTHORIZED.getReasonPhrase(),
            ex.getMessage(), 
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(exceptionResponse);
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ApiException> handleTooManyRequestsException(TooManyRequestsException ex, HttpServletRequest request){
        
        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(), 
            HttpStatus.TOO_MANY_REQUESTS.value(), 
            HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
            ex.getMessage(), 
            request.getRequestURI()
        );

        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .body(exceptionResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiException> handleGenericException(Exception ex, HttpServletRequest request) {

        ApiException exceptionResponse = new ApiException(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
            request.getRequestURI(),
            "Something went wrong! please try again later" 
        );

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(exceptionResponse);
    }
}