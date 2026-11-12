package com.survey.survey_be.presentation.rest.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.mapper.UserMapper;
import com.survey.survey_be.presentation.rest.dto.request.UserUpdateRequest;
import com.survey.survey_be.presentation.rest.dto.response.AuthenticationResponse;
import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;
import com.survey.survey_be.presentation.rest.dto.response.UserResponse;
import com.survey.survey_be.presentation.rest.exceptions.ResourceNotFound;
import com.survey.survey_be.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor 
public class UserController {
    private final UserMapper userMapper;
    private final UserService userService;
    /**
     * User API 
     */
    @GetMapping("/me")
    public ResponseEntity<BaseResponse<UserResponse>> getMyProfile(
        @AuthenticationPrincipal User currentUser,
        HttpServletRequest httpRequest
    ) {
        if (currentUser == null) {
            throw new ResourceNotFound("User", "User not found in context");
        }

        UserResponse response = userMapper.toResponse(currentUser);
        BaseResponse<UserResponse> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "Profile retrieved successfully",
            response,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PutMapping("/me")
    public ResponseEntity<BaseResponse<AuthenticationResponse>> updateMyProfile(
        @AuthenticationPrincipal User currentUser,
        @Valid @RequestBody UserUpdateRequest req,
        HttpServletRequest httpRequest
    ) {
        if (currentUser == null) {
            throw new ResourceNotFound("User", "User not found in context");
        }
        // Ver 1: if return UserResponnse, when after updating profile, the token will read the old 
        // username, which has been channged (or not, depending on what you change)
        // Therefore, the JwtAuthenticationFilter reads it, sees the differences, returns empty or error
        // UserResponse response = userService.updateProfile(currentUser, req);

        // Ver 2: If return AuthenticationResponse, when after updating profile, there are new tokens
        // Therefore, FE app can change the token in the storage
        AuthenticationResponse response = userService.updateProfile(currentUser, req);
        BaseResponse<AuthenticationResponse> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "Profile updated successfully. Please use the new tokens.",
            response,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(body);
    }

    @DeleteMapping ("/me")
    public ResponseEntity<BaseResponse<Void>> deleteMyProfile(
        @AuthenticationPrincipal User currentUser,
        HttpServletRequest httpRequest
    ) {
        if (currentUser == null) {
            throw new ResourceNotFound("User", "User not found in context");
        }

        userService.deleteProfile(currentUser);
        
        // After deleting, the client should clear their JWT
        BaseResponse<Void> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "Account deleted successfully",
            httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(body);
    }

}
