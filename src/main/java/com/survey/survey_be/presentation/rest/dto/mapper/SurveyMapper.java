package com.survey.survey_be.presentation.rest.dto.mapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.survey.survey_be.entities.Option;
import com.survey.survey_be.entities.Question;
import com.survey.survey_be.entities.Survey;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.presentation.rest.dto.response.OptionResponse;
import com.survey.survey_be.presentation.rest.dto.response.SurveyCreatedResponse;
import com.survey.survey_be.presentation.rest.dto.response.UserResponse;
import com.survey.survey_be.presentation.rest.exceptions.QuestionResponse;

@Component 
public class SurveyMapper {

    public SurveyCreatedResponse toResponse(Survey survey) {
        if (survey == null) return null;

        return SurveyCreatedResponse.builder()
                .id(survey.getId())
                .title(survey.getTitle())
                .description(survey.getDescription())
                .status(survey.getStatus())
                .publishedAt(survey.getPublishedAt())
                .createdAt(survey.getCreatedAt())
                .updatedAt(survey.getUpdatedAt())
                .owner(toUserResponse(survey.getOwner()))
                .questions(toQuestionResponseList(survey.getQuestions()))
                .build();
    }

    private UserResponse toUserResponse(User user) {
        if (user == null) return null;
        
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole() != null ? user.getRole().getName() : null)
                .build();
    }

    private List<QuestionResponse> toQuestionResponseList(Set<Question> questions) {
        if (questions == null) return null;
        
        return questions.stream()
                .map(this::toQuestionResponse)
                .collect(Collectors.toList());
    }

    private QuestionResponse toQuestionResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .text(question.getText())
                .type(question.getType())
                .orderIndex(question.getOrderIndex())
                .options(toOptionResponseList(question.getOptions()))
                .build();
    }

    // An options is a Set<Option>, we map it to a List<OptionResponse> for clean JSON
    private Set<OptionResponse> toOptionResponseList(Set<Option> options) {
        if (options == null) return null;
        return options.stream()
                .map(option -> OptionResponse.builder()
                        .id(option.getId())
                        .text(option.getText())
                        .orderIndex(option.getOrderIndex())
                        .build())
                .collect(Collectors.toSet());
    }
}
