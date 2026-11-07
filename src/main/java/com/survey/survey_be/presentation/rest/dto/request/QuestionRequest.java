package com.survey.survey_be.presentation.rest.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data 
public class QuestionRequest {
    @NotBlank(message = "Text is required in a question")
    private String text;
    private String type;
    private Integer orderIndex;
    private List<OptionRequest> options;
}
