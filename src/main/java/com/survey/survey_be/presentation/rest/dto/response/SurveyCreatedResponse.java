package com.survey.survey_be.presentation.rest.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.survey.survey_be.entities.SurveyStatus;
import com.survey.survey_be.presentation.rest.exceptions.QuestionResponse;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class SurveyCreatedResponse {
    private UUID id;
    private String title;
    private String description;
    private SurveyStatus status;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Nested DTOs instead of Entities
    private UserResponse owner;
    private List<QuestionResponse> questions;
}
