package com.survey.survey_be.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class VoteResponse {
    private Long voteId;
    private String message;
}
