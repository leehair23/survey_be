package com.survey.survey_be.presentation.rest.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.survey.survey_be.presentation.rest.dto.request.VoteRequest;
import com.survey.survey_be.presentation.rest.dto.response.BaseResponse;
import com.survey.survey_be.presentation.rest.dto.response.VoteResponse;
import com.survey.survey_be.presentation.rest.dto.response.VoteTotalResultResponse;
import com.survey.survey_be.services.VoteService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor 
public class VoteController {
    private final VoteService voteService;
    
    @PostMapping
    public ResponseEntity<BaseResponse<VoteResponse>> castVote(
        @Valid @RequestBody VoteRequest req,
        HttpServletRequest httpRequest
    ) {
        VoteResponse response = voteService.castVote(req);
        BaseResponse<VoteResponse> body = BaseResponse.success(                
            HttpStatus.CREATED.value(),
            "Vote cast successfully",
            response,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }    

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<VoteTotalResultResponse>> getVotingResultById(
        @PathVariable UUID id, // Survey Id
        HttpServletRequest httpRequest
    ) {
        VoteTotalResultResponse response = voteService.getVotingStatistics(id);
        BaseResponse<VoteTotalResultResponse> body = BaseResponse.success(                
            HttpStatus.OK.value(),
            "Voting statistics retrieved successfully",
            response,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }
    

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<BaseResponse<HashMap<String, VoteTotalResultResponse>>> getAllVotingStatistics(
        HttpServletRequest httpRequest
    ) {
        HashMap<String, VoteTotalResultResponse> response = voteService.getAllVotingStatistics();
        BaseResponse<HashMap<String, VoteTotalResultResponse>> body = BaseResponse.success(                
            HttpStatus.OK.value(),
            "Voting statistics retrieved successfully",
            response,
            httpRequest.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }
}
