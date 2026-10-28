package com.survey.survey_be.presentation.rest.exceptions;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice // Intercepts exceptions thrown from ANY @RestController or @Controller from the entire app
@Slf4j
public class GlobalExceptionHandler {
    // Handle any validation error from Jpa 
    // Customize the error message from redundant fields to only actual default message 
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException exc) {
        Map<String, String> errors = new HashMap<>();

        exc.getBindingResult().getFieldErrors().forEach(
            er -> errors.put(er.getField(), er.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errors);
    }

    // @ExceptionHandler(EmailAlreadyExistsException.class)
    // public ResponseEntity<Map<String, String>> handleEmailAlreadyExistsException(EmailAlreadyExistsException exc) {
    //     log.warn("Email address already exists {}", exc.getMessage());
    //     Map<String, String> errors = new HashMap<>();
    //     errors.put("message", "Email address already exists");
    //     return ResponseEntity.badRequest().body(errors);
    // }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeDataMismatchException(MethodArgumentTypeMismatchException exc) {
        String message = String.format(
            "Invalid value '%s' for parameter '%s'. Expected type: %s",
            exc.getValue(),
            exc.getName(),
            exc.getRequiredType().getSimpleName()
        );
        log.warn(message);
        Map<String, String> errors = new HashMap<>();
        errors.put("message", message);
        return ResponseEntity.badRequest().body(errors);
    }
}
