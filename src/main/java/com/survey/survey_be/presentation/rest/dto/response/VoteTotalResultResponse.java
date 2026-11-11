package com.survey.survey_be.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class VoteTotalResultResponse {
    private Integer totalCount;
    private Integer totalQuestionsWithChoiceCounnt;
    private Integer totalTextAnswerCount;
    private Integer totalRatingCount;
}