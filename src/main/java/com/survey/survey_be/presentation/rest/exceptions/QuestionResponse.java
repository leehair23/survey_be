package com.survey.survey_be.presentation.rest.exceptions;

import java.util.Set;
import java.util.UUID;

import com.survey.survey_be.entities.QuestionType;
import com.survey.survey_be.presentation.rest.dto.response.OptionResponse;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class QuestionResponse {
    private UUID id;
    private String text;
    private QuestionType type;
    private Integer orderIndex;
    private Set<OptionResponse> options;

}
