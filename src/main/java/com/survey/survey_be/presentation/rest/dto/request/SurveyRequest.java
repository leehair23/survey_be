package com.survey.survey_be.presentation.rest.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data 
public class SurveyRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String status; // "DRAFT" or "PUBLISHED"

    @Valid // Validates nested objects
    @NotEmpty(message = "A survey must have at least one question")
    private List<QuestionRequest> questions;

}
