package com.survey.survey_be.presentation.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * This is the basic response Register and SignIn can use it directly 
 * 
 */
@Data 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class AuthenticationResponse {
    @JsonProperty ("access_token")
    private String accessToken;

    @JsonProperty("refresh_token")
    private String refreshToken;
}
