package com.survey.survey_be.presentation.rest.controllers;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.survey.survey_be.presentation.rest.dto.request.RegisterRequest;
import com.survey.survey_be.presentation.rest.dto.request.SignInRequest;
import com.survey.survey_be.presentation.rest.dto.response.AuthenticationResponse;
import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;
import com.survey.survey_be.services.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/auth")
@RequiredArgsConstructor 
@Slf4j 
public class AuthController {
    private final AuthService authService;
    
    @PostMapping("/register")
    public ResponseEntity<BaseResponse<AuthenticationResponse>> register
    (
       @Valid @RequestBody RegisterRequest request,
       HttpServletRequest httpRequest
    ) {
        log.info("Register request for email: {}", request.getEmail());  
        AuthenticationResponse response = authService.register(request);

        BaseResponse<AuthenticationResponse> body = BaseResponse.success(
                HttpStatus.CREATED.value(),
                "Register successfully",
                response,
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<BaseResponse<AuthenticationResponse>> signIn
    (
       @Valid @RequestBody SignInRequest request,
       HttpServletRequest httpRequest,
       HttpServletResponse response
    ) {
        log.info("Sign in request for username: {}", request.getUsername());  
        AuthenticationResponse tokenPairs = authService.signin(request);

        // Extract access token from the pairs
        String token = tokenPairs.getAccessToken();

        // Setup cookie
        Cookie cookie = new Cookie("accessToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(3600);

        // Attach the cookie to the response 
        response.addCookie(cookie);

        BaseResponse<AuthenticationResponse> body = BaseResponse.success(
                HttpStatus.OK.value(),
                "Login successfully",
                tokenPairs,
                httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping("/signout")
    public ResponseEntity<BaseResponse<?>> logout(       
        HttpServletRequest httpRequest,
        HttpServletResponse response
    ){
        Cookie cookie = new Cookie("accessToken", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
               
        BaseResponse<AuthenticationResponse> body = BaseResponse.success(
                HttpStatus.OK.value(),
                "Logout successfully",
                null,
                httpRequest.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    // @PostMapping("/refresh-token")
    // public ResponseEntity<AuthenticationResponse> refreshToken(HttpServletRequest request, HttpServletResponse response){
    //     AuthenticationResponse authenticationResponse = authService.refreshToken(request);
    //     if (authenticationResponse == null) return ResponseEntity.status(403).build();
    //     setTokenCookie(response, authenticationResponse.getAccessToken());
    //     return ResponseEntity.ok(authenticationResponse);
    // }

    
    private void setTokenCookie(HttpServletResponse response, String token){
        ResponseCookie cookie = ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
