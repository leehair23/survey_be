package com.survey.survey_be.presentation.config.filters;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor 
@Slf4j 
public class CustomSecurityExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    // This handles 401 Unauthorized (No token, expired token, etc.)
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        writeErrorResponse(
                response, 
                HttpStatus.UNAUTHORIZED, 
                "Unauthorized", 
                "Authentication is required to access this resource.", 
                request.getRequestURI()
        );
    }

    // This handles 403 Forbidden (Authenticated, but lacks permission)
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        writeErrorResponse(
                response, 
                HttpStatus.FORBIDDEN, 
                "Forbidden", 
                "Access Denied: You do not have permission to access this resource.", 
                request.getRequestURI()
        );
    }

    // Helper method so we don't duplicate code
    private void writeErrorResponse(HttpServletResponse response, HttpStatus status, String error, String message, String path) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Using Jackson to map a Map (or you could use your BaseResponse class)
        // This guarantees the JSON is perfectly formatted and escapes quotes properly.
        var body = new SecurityErrorResponse(
                LocalDateTime.now().toString(),
                status.value(),
                error,
                message,
                path
        );

        objectMapper.writeValue(response.getWriter(), body);
    }

    // Inner record for clean JSON serialization
    public record SecurityErrorResponse(
            String timestamp,
            int status,
            String error,
            String message,
            String path
    ) {}
}
