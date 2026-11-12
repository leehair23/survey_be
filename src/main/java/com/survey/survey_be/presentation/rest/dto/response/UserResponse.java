package com.survey.survey_be.presentation.rest.dto.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class UserResponse {
    private UUID id;
    private String username;
    private String email;
    private String role;
}
