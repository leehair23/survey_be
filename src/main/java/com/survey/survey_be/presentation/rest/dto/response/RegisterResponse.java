package com.survey.survey_be.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

import javax.management.relation.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* Response DTO for public registration.
* Presentation layer - API contract.
*/
@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 
public class RegisterResponse {
    private UUID userId;
    private String username;
    private String email;
    private Role role;
    private Boolean enabled;
    private Instant createdDate;
}
