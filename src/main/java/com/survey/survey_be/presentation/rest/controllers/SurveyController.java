package com.survey.survey_be.presentation.rest.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.survey.survey_be.entities.Survey;
import com.survey.survey_be.presentation.rest.dto.request.StatusUpdateRequest;
import com.survey.survey_be.presentation.rest.dto.request.SurveyRequest;
import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;
import com.survey.survey_be.services.SurveyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping ("/api/v1/surveys")
@RequiredArgsConstructor 
public class SurveyController {
    private final SurveyService surveyService;

    /**
     * Admin endpoints
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<Survey>> updateSurveyStatus(
        @PathVariable UUID id,
        @Valid @RequestBody StatusUpdateRequest req,
        HttpServletRequest httpRequest
    ) {
        Survey updatedSurvey = surveyService.updateSurveyStatus(id, req.getStatus());
        
        BaseResponse<Survey> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "Survey status updated successfully",
            updatedSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<List<Survey>>> getSurveys(
        @RequestParam(required = false) String status,
        HttpServletRequest httpRequest
    ) {
        List<Survey> listOfSurveys = surveyService.getAllSurveysForAdmin(status);
        BaseResponse<List<Survey>> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "List of surveys retrieved successfully",
            listOfSurveys,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<Survey>> createSurvey(
        @Valid @RequestBody SurveyRequest req,
        HttpServletRequest httpRequest
    ) {
        Survey createdSurvey = surveyService.creatSurvey(req);
        BaseResponse<Survey> body = BaseResponse.success(
            HttpStatus.CREATED.value(),
            "Survey created successfully",
            createdSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<Survey>> updateSurvey(
        @PathVariable UUID id,
        @Valid @RequestBody SurveyRequest req,
        HttpServletRequest httpRequest
    ) {
        Survey updatedSurvey = surveyService.updateSurvey(id, req);
        BaseResponse<Survey> body = BaseResponse.success(
            HttpStatus.CREATED.value(),
            "Survey updated successfully",
            updatedSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    } 

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<Void>> deleteSurvey(
            @PathVariable UUID id,
            HttpServletRequest httpRequest
    ) {
        surveyService.deleteSurvey(id);
        BaseResponse<Void> body = BaseResponse.success(
            HttpStatus.CREATED.value(),
            "Survey deleted successfully",
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping 
    public ResponseEntity<BaseResponse<List<Survey>>> getAllAvailableSurveys(
            HttpServletRequest httpRequest) {
        
        List<Survey> surveys = surveyService.getAvailableSurveys();
        
        BaseResponse<List<Survey>> body = BaseResponse.success(
                HttpStatus.OK.value(),
                "Surveys retrieved successfully",
                surveys,
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(body);
    }

}
