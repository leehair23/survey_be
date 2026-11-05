package com.survey.survey_be.presentation.rest.exceptions;

import lombok.Getter;

@Getter 
public class ResourceNotFound extends RuntimeException {
    private final String resourceName;
    
    public ResourceNotFound(String resourceName, String message) {
        super(message);
        this.resourceName = resourceName;
    }
}
