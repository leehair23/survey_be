package com.survey.survey_be.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data 
public class StatusUpdateRequest {
    @NotBlank (message = "Status is required")
    @Pattern (regexp = "^(?i)(DRAFT|PUBLISHED)$", message = "Status must be either DRAFT or PUBLISHED")
    private String status; // "DRAFT" or "PUBLISHED"
}