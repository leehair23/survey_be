package com.survey.survey_be.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data 
public class OptionRequest {
    @NotBlank(message = "Text is required for an option")
    private String text;
    private Integer orderIndex;
}
