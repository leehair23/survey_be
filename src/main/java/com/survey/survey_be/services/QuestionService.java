package com.survey.survey_be.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.survey.survey_be.entities.Question;
import com.survey.survey_be.entities.SurveyStatus;
import com.survey.survey_be.presentation.rest.exceptions.ResourceNotFound;
import com.survey.survey_be.repositories.QuestionRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class QuestionService {

    private final QuestionRepository questionRepository;

    @Transactional (readOnly = true)
    public Question getVotableQuestion(UUID questionId) {
        /**
         * Fetches a question and validates that it is safe to interact with.
         * Throws an error if the question doesn't exist or belongs to an unpublished survey.
         */
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFound("Question", "Question not found"));

        // Check if the survey that holds the questionn is deleted or not 
        if (question.getSurvey() == null) {
                throw new ResourceNotFound("Survey", "The survey associated with this question no longer exists.");
        }

        // Validate that the survey this question belongs to is published
        if (question.getSurvey().getStatus() != SurveyStatus.PUBLISHED) {
            throw new IllegalArgumentException("You cannot vote on a survey that is not published.");
        }

        return question;
    }
}
