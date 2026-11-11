package com.survey.survey_be.presentation.rest.dto.request;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class VoteRequest {
    @NotNull (message = "Question ID is required")
    private UUID questionId;

    // For Single choice and Multiple choices 
    private Set<UUID> optionIds; 
    // For Text answer
    private String textAnswer;
    // For Rating answer
    private Integer ratingValue;
}
