package com.survey.survey_be.services;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.survey.survey_be.entities.Question;
import com.survey.survey_be.entities.Survey;
import com.survey.survey_be.entities.SurveyStatus;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.entities.Option;
import com.survey.survey_be.presentation.rest.dto.mapper.SurveyMapper;
import com.survey.survey_be.presentation.rest.dto.request.QuestionRequest;
import com.survey.survey_be.presentation.rest.dto.request.SurveyRequest;
import com.survey.survey_be.presentation.rest.dto.response.SurveyCreatedResponse;
import com.survey.survey_be.presentation.rest.exceptions.ResourceNotFound;
import com.survey.survey_be.repositories.SurveyRepository;
import com.survey.survey_be.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor 
@Slf4j 
public class SurveyService {
    private final SurveyRepository surveyRepository;
    private final UserRepository userRepository;
    private final SurveyMapper surveyMapper; 

    @Transactional 
    public SurveyCreatedResponse creatSurvey(SurveyRequest req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User owner = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFound("User", "User not found"));
        SurveyStatus initialStatus = req.getStatus() != null ? req.getStatus() : SurveyStatus.DRAFT;
        Survey survey = Survey.builder()
            .title(req.getTitle())
            .description(req.getDescription())
            .status(initialStatus)
            .owner(owner)
            .build();
        handlePublishDate(survey, initialStatus);
        mapQuestionsToSurvey(req.getQuestions(), survey);
        Survey savedInstance = surveyRepository.save(survey);
        return surveyMapper.toResponse(savedInstance);
    }

    @Transactional
    public SurveyCreatedResponse updateSurvey(UUID id, SurveyRequest req) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Survey", "Survey not found with ID: " + id));

        survey.setTitle(req.getTitle());
        survey.setDescription(req.getDescription());
        
        // Check if the status is actually changing before updating it
        SurveyStatus status = req.getStatus();

        if (status != null) {
            survey.setStatus(status);
            handlePublishDate(survey, status);
        }

        // Clear existing questions and replace with new ones
        mapQuestionsToSurvey(req.getQuestions(), survey);
        Survey savedInstance = surveyRepository.save(survey);
        return surveyMapper.toResponse(savedInstance);
    }

    @Transactional
    public void deleteSurvey(UUID id) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Survey", "Survey not found with ID: " + id));
        surveyRepository.delete(survey); 
    }

    @Transactional
    public void updateSurveyStatus(UUID id, SurveyStatus newStatus) {        
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Survey", "Survey not found with ID: " + id));
        survey.setStatus(newStatus);
        handlePublishDate(survey, newStatus);        
        // Survey savedInstance = 
        surveyRepository.save(survey);
        // return surveyMapper.toResponse(savedInstance);
        return;
    }
    
    @Transactional(readOnly = true)
    public List<SurveyCreatedResponse> getAllSurveysForAdmin(String status) {
        List<Survey> surveys;
        if (status != null && !status.isBlank()) {
            SurveyStatus enumStatus = SurveyStatus.valueOf(status.toUpperCase());
            surveys = surveyRepository.findByStatusOrderByCreatedAtDesc(enumStatus);
        } else {
            surveys = surveyRepository.findAllByOrderByCreatedAtDesc();
        }
        
        return surveys.stream()
                .map(surveyMapper::toResponse)
                .collect(Collectors.toList());    
    }
    
    @Transactional(readOnly = true)
    public List<SurveyCreatedResponse> getAvailableSurveys() { 
        List<Survey> surveys = surveyRepository.findByStatusOrderByCreatedAtDesc(SurveyStatus.PUBLISHED);
        return surveys.stream()
                .map(surveyMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SurveyCreatedResponse getSurveyById(UUID id) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Survey",
                        "Survey not found with ID: " + id));
        return surveyMapper.toResponse(survey);
    }

    // Helper method to handle the publication logic
    private void handlePublishDate(Survey survey, SurveyStatus status) {
        if (status == SurveyStatus.PUBLISHED) {
            survey.setPublishedAt(LocalDateTime.now());
        }
    }

    // Helper method to map nested DTOs to Entities
    private void mapQuestionsToSurvey(List<QuestionRequest> questionRequests, Survey survey) {
        if (questionRequests == null) return;

        // Clear the existing list. 
        // Because of orphanRemoval = true, Hibernate will automatically delete 
        // the old questions (and their options) from the database.
        survey.getQuestions().clear();

        // Build the new questions and add them to the same list 
        Set<Question> newQuestions = questionRequests.stream().map(qReq -> {
                Question question = Question.builder()
                        .text(qReq.getText())
                        .type(qReq.getType())
                        .orderIndex(qReq.getOrderIndex())
                        .survey(survey)
                        .build();
                if (qReq.getOptions() != null) {
                    Set<Option> options = qReq.getOptions().stream().map(oReq -> 
                        Option.builder()
                            .text(oReq.getText())
                            .orderIndex(oReq.getOrderIndex())
                            .question(question)
                            .build()
                    ).collect(Collectors.toCollection(LinkedHashSet::new));
                    question.setOptions(options);
                }
                return question;
            }).collect(Collectors.toCollection(LinkedHashSet::new));

        survey.getQuestions().addAll(newQuestions);
    }

}
