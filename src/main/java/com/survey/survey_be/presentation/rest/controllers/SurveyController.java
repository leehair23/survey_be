package com.survey.survey_be.presentation.rest.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.survey.survey_be.presentation.rest.dto.request.StatusUpdateRequest;
import com.survey.survey_be.presentation.rest.dto.request.SurveyRequest;
import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;
import com.survey.survey_be.presentation.rest.dto.response.SurveyCreatedResponse;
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

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    // public ResponseEntity<BaseResponse<SurveyCreatedResponse>> updateSurveyStatus(
    public ResponseEntity<BaseResponse<Void>> updateSurveyStatus(
        @PathVariable UUID id,
        @Valid @RequestBody StatusUpdateRequest req,
        HttpServletRequest httpRequest
    ) {
        // SurveyCreatedResponse updatedSurvey = surveyService.updateSurveyStatus(id, req.getStatus());
        surveyService.updateSurveyStatus(id, req.getStatus());        
        BaseResponse<Void> body = BaseResponse.success( // Replace Void with SurveyCreatedResponse
            HttpStatus.OK.value(),
            "Survey status updated successfully",
            // updatedSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<SurveyCreatedResponse>> getSurveyById(
        @PathVariable UUID id,
        HttpServletRequest httpRequest
    ) {
        SurveyCreatedResponse updatedSurvey = surveyService.getSurveyById(id);
        BaseResponse<SurveyCreatedResponse> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "A survey returned successfully",
            updatedSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<List<SurveyCreatedResponse>>> getSurveys(
        @RequestParam(required = false) String status,
        HttpServletRequest httpRequest
    ) {
        List<SurveyCreatedResponse> listOfSurveys = surveyService.getAllSurveysForAdmin(status);
        BaseResponse<List<SurveyCreatedResponse>> body = BaseResponse.success(
            HttpStatus.OK.value(),
            "List of surveys retrieved successfully",
            listOfSurveys,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<SurveyCreatedResponse>> createSurvey(
        @Valid @RequestBody SurveyRequest req,
        HttpServletRequest httpRequest
    ) {
        SurveyCreatedResponse createdSurvey = surveyService.creatSurvey(req);
        BaseResponse<SurveyCreatedResponse> body = BaseResponse.success(
            HttpStatus.CREATED.value(),
            "Survey created successfully",
            createdSurvey,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<SurveyCreatedResponse>> updateSurvey(
        @PathVariable UUID id,
        @Valid @RequestBody SurveyRequest req,
        HttpServletRequest httpRequest
    ) {
        SurveyCreatedResponse updatedSurvey = surveyService.updateSurvey(id, req);
        BaseResponse<SurveyCreatedResponse> body = BaseResponse.success(
            HttpStatus.OK.value(),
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
            HttpStatus.OK.value(),
            "Survey deleted successfully",
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping 
    public ResponseEntity<BaseResponse<List<SurveyCreatedResponse>>> getAllAvailableSurveys(
            HttpServletRequest httpRequest) {
        
        List<SurveyCreatedResponse> surveys = surveyService.getAvailableSurveys();
        
        BaseResponse<List<SurveyCreatedResponse>> body = BaseResponse.success(
                HttpStatus.OK.value(),
                "Surveys retrieved successfully",
                surveys,
                httpRequest.getRequestURI()
        );
        return ResponseEntity.ok(body);
    }
}
