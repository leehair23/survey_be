package com.survey.survey_be.presentation.rest.exceptions;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice // Intercepts exceptions thrown from ANY @RestController or @Controller from the entire app
@Slf4j
public class GlobalExceptionHandler {
    // Handle any validation error from Jpa 
    // Customize the error message from redundant fields to only actual default message 
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Void>> handleValidationException(
            MethodArgumentNotValidException exc,
            HttpServletRequest request) {
        
        // Get the first validation error message (or you can concatenate them)
        String errorMessage = exc.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");

        BaseResponse<Void> body = BaseResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "VALIDATION_ERROR",
                errorMessage,
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(body);
    }


    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<BaseResponse<Void>>  handleEmailAlreadyExistsException(
        EmailAlreadyExistsException exc, 
        HttpServletRequest request
    ) {
        log.warn("Email address already exists {}", exc.getMessage());
        BaseResponse<Void> body = BaseResponse.error(
                HttpStatus.CONFLICT.value(), // 409 Conflict (better than 400 for duplicates)
                HttpStatus.CONFLICT.getReasonPhrase(),
                "AUTH_EmailAlreadyExists", // Custom error code for duplicate email/username
                exc.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<BaseResponse<Void>> handleTypeDataMismatchException(
            MethodArgumentTypeMismatchException exc,
            HttpServletRequest request) {
        
        String message = String.format(
            "Invalid value '%s' for parameter '%s'. Expected type: %s",
            exc.getValue(),
            exc.getName(),
            exc.getRequiredType() != null ? exc.getRequiredType().getSimpleName() : "unknown"
        );
        log.warn(message);

        BaseResponse<Void> body = BaseResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "TYPE_MISMATCH",
                message,
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<BaseResponse<Void>> handleUsernameAlreadyExistsException(
        UsernameAlreadyExistsException exc, 
        HttpServletRequest request
    ) {
        log.warn("Username already exists {}", exc.getMessage());
        BaseResponse<Void> body = BaseResponse.error(
                HttpStatus.CONFLICT.value(), 
                HttpStatus.CONFLICT.getReasonPhrase(),
                "AUTH_UsernameAlreadyExists", 
                exc.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
