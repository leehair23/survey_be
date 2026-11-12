package com.survey.survey_be.presentation.rest.dto.mapper;

import org.springframework.stereotype.Component;

import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.response.UserResponse;

@Component 
public class UserMapper {
    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .build();
    }

}
