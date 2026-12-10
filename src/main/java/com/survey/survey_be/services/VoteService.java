package com.survey.survey_be.services;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.survey.survey_be.entities.Option;
import com.survey.survey_be.entities.Question;
import com.survey.survey_be.entities.QuestionType;
import com.survey.survey_be.entities.Survey;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.entities.Vote;
import com.survey.survey_be.presentation.rest.dto.request.VoteRequest;
import com.survey.survey_be.presentation.rest.dto.response.VoteResponse;
import com.survey.survey_be.presentation.rest.dto.response.VoteTotalResultResponse;
import com.survey.survey_be.presentation.rest.exceptions.ResourceNotFound;
import com.survey.survey_be.repositories.OptionRepository;
import com.survey.survey_be.repositories.SurveyRepository;
import com.survey.survey_be.repositories.UserRepository;
import com.survey.survey_be.repositories.VoteRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class VoteService {
    private final UserRepository userRepository;
    private final OptionRepository optionRepository;
    private final SurveyRepository surveyRepository;
    private final VoteRepository voteRepository;
    private final QuestionService questionService;

    @Transactional 
    public VoteResponse castVote(VoteRequest req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User voter = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFound("User", "User not found"));
        
        Question q = questionService.getVotableQuestion(req.getQuestionId());
        Survey survey = q.getSurvey();

        // Check if a vote exists
        Optional<Vote> existingVoteOpt = voteRepository.findByVoterAndQuestion(voter, q);
        Vote vote;

        if (existingVoteOpt.isPresent()) {
            vote = existingVoteOpt.get();
            
            // Has the survey been updated since the vote was cast?
            if (survey.getUpdatedAt() != null && vote.getCreatedAt() != null 
                && survey.getUpdatedAt().isAfter(vote.getCreatedAt())) {
                
                // Allowed to update the vote
                // If it was a choice, subtract the old vote counts
                if (vote.getOptions() != null) {
                    for (Option oldOp : vote.getOptions()) {
                        oldOp.setVoteCount(oldOp.getVoteCount() - 1);
                    }
                    optionRepository.saveAll(vote.getOptions());
                    vote.getOptions().clear();
                }
            } else {
                // Survey has not been updated, block duplicate voting
                throw new IllegalArgumentException("You have already voted on this question.");
            }
        } else {
            // No vote exists, create a new one
            vote = Vote.builder()
                .voter(voter)
                .question(q)
                .survey(survey)
                .build();
        }

        // Apply the new answer
        QuestionType questionType = q.getType();

        if (QuestionType.SINGLE_CHOICE.equals(questionType) || QuestionType.MULTIPLE_CHOICE.equals(questionType)) {
            if (req.getOptionIds() == null || req.getOptionIds().isEmpty()) {
                throw new IllegalArgumentException("At least one option must be selected.");
            }
            List<Option> selectedOptions = optionRepository.findAllById(req.getOptionIds());
            for (Option op: selectedOptions) {
                op.setVoteCount(op.getVoteCount() + 1);
            }
            optionRepository.saveAll(selectedOptions);
            vote.setOptions(new LinkedHashSet<>(selectedOptions));
        }

        if (QuestionType.TEXT_ANSWER.equals(questionType)) {
            if (req.getTextAnswer() == null || req.getTextAnswer().isBlank()) {
                throw new IllegalArgumentException("Text answer cannot be empty."); 
            }
            vote.setTextAnswer(req.getTextAnswer());
        }

        if (QuestionType.RATING.equals(questionType)) {
            if (req.getRatingValue() == null || req.getRatingValue() < 1 || req.getRatingValue() > 10) {
                throw new IllegalArgumentException("Rating must be between 1 and 10.");
            }
            vote.setRatingValue(req.getRatingValue());
        }

        // Because we might be updating an existing vote, JPA will handle the UPDATE
        Vote saved = voteRepository.save(vote); 
        return VoteResponse.builder().voteId(saved.getId()).message("Vote casted successfully").build();
    }

    @Transactional(readOnly = true)
    public VoteTotalResultResponse getVotingStatistics(UUID id) {
        surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Survey", "Survey not found with ID: " + id));

        int totalCount = voteRepository.countBySurveyId(id);
        int choiceCount = voteRepository.countChoiceAnswersBySurveyId(id);
        int textCount = voteRepository.countTextAnswersBySurveyId(id);
        int ratingCount = voteRepository.countRatingAnswersBySurveyId(id);

        return VoteTotalResultResponse.builder()
                .totalCount(totalCount)
                .totalQuestionsWithChoiceCounnt(choiceCount)
                .totalTextAnswerCount(textCount)
                .totalRatingCount(ratingCount)
                .build();
    }

    /**
     * Version 1 might create N+1 problem due to the fact that for each survey, each of them fires 4 queries
     */
    // @Transactional(readOnly = true)
    // public HashMap<String, VoteTotalResultResponse> getAllVotingStatistics() {
    //     // Get all Surveys
    //     List<Survey> surveys = surveyRepository.findAll();
    //     // Map the surveys with key as their titles, value as the statistics 
    //     return surveys.stream()
    //         .collect(Collectors.toMap(Survey::getTitle, survey -> {
    //             UUID id = survey.getId();
    //             int totalCount = voteRepository.countBySurveyId(id);
    //             int totalQuestionsWithChoiceCounnt = voteRepository.countChoiceAnswersBySurveyId(id);
    //             int totalTextAnswerCount = voteRepository.countTextAnswersBySurveyId(id);
    //             int totalRatingCount = voteRepository.countRatingAnswersBySurveyId(id);
    //             return VoteTotalResultResponse.builder()
    //                 .totalCount(totalCount)
    //                 .totalQuestionsWithChoiceCounnt(totalQuestionsWithChoiceCounnt)
    //                 .totalRatingCount(totalRatingCount)
    //                 .totalTextAnswerCount(totalTextAnswerCount)
    //                 .build();
    //         }, 
    //         // If a duplicate title is found, keep the first one
    //         (existing, replacement) -> existing,
    //         HashMap::new 
    //     ));
    // }

    /**
     * Version 2 query data based on the group that will be categorized, there are onnly 4 queries 
     */
    @Transactional(readOnly = true)
    public HashMap<String, VoteTotalResultResponse> getAllVotingStatistics() {
        List<Survey> surveys = surveyRepository.findAll();

        // Fetch all counts in exactly 4 queries
        Map<UUID, Long> totalVotes = convertToMap(voteRepository.countTotalVotesGroupedBySurvey());
        Map<UUID, Long> choiceAnswers = convertToMap(voteRepository.countChoiceAnswersGroupedBySurvey());
        Map<UUID, Long> textAnswers = convertToMap(voteRepository.countTextAnswersGroupedBySurvey());
        Map<UUID, Long> ratingAnswers = convertToMap(voteRepository.countRatingAnswersGroupedBySurvey());

        // Map the results together
        return surveys.stream()
                .collect(Collectors.toMap(
                    Survey::getTitle,
                    survey -> {
                        UUID id = survey.getId();
                        return VoteTotalResultResponse.builder()
                            // Lookup the value by id, then get the value, 
                            // if it doesnt exist, return default value of 0L (0 here is Long)
                            // then convert it into Integer
                            .totalCount(totalVotes.getOrDefault(id, 0L).intValue())
                            .totalQuestionsWithChoiceCounnt(choiceAnswers.getOrDefault(id, 0L).intValue())
                            .totalTextAnswerCount(textAnswers.getOrDefault(id, 0L).intValue())
                            .totalRatingCount(ratingAnswers.getOrDefault(id, 0L).intValue())
                            .build();
                    },
                    (existing, replacement) -> existing,
                    HashMap::new
                ));
    }

    // Helper method to convert the Object[] list into a Map<UUID, Long>
    private Map<UUID, Long> convertToMap(List<Object[]> results) {
        return results.stream()
                .collect(Collectors.toMap(
                    row -> (UUID) row[0],
                    row -> (Long) row[1]
                ));
    }

    
}
