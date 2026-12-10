package com.survey.survey_be.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.survey.survey_be.entities.Question;
import com.survey.survey_be.entities.User;
import com.survey.survey_be.entities.Vote;

@Repository 
public interface VoteRepository extends JpaRepository<Vote, Long>{
    boolean existsByVoterAndQuestion(User voter, Question question);
    Optional<Vote> findByVoterAndQuestion(User voter, Question question);

    /**
     * Version 1: 4 queries for each survey id 
     */
    // Total votes for a survey
    int countBySurveyId(UUID surveyId);
    // Total answers for Choice questions (checks if the options Set is not empty)
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.survey.id = :surveyId AND v.options IS NOT EMPTY")
    int countChoiceAnswersBySurveyId(@Param("surveyId") UUID surveyId);
    // Total answers for Text questions
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.survey.id = :surveyId AND v.textAnswer IS NOT NULL AND v.textAnswer <> ''")
    int countTextAnswersBySurveyId(@Param("surveyId") UUID surveyId);
    // Total answers for Rating questions
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.survey.id = :surveyId AND v.ratingValue IS NOT NULL")
    int countRatingAnswersBySurveyId(@Param("surveyId") UUID surveyId);

    /**
     * Version 2: only get the statistics based on group 
     */
    // Get total votes grouped by survey
    @Query("SELECT v.survey.id, COUNT(v) FROM Vote v GROUP BY v.survey.id")
    List<Object[]> countTotalVotesGroupedBySurvey();

    // Get total choice answers grouped by survey
    @Query("SELECT v.survey.id, COUNT(v) FROM Vote v WHERE v.options IS NOT EMPTY GROUP BY v.survey.id")
    List<Object[]> countChoiceAnswersGroupedBySurvey();

    // Get total text answers grouped by survey
    @Query("SELECT v.survey.id, COUNT(v) FROM Vote v WHERE v.textAnswer IS NOT NULL AND v.textAnswer <> '' GROUP BY v.survey.id")
    List<Object[]> countTextAnswersGroupedBySurvey();

    // Get total rating answers grouped by survey
    @Query("SELECT v.survey.id, COUNT(v) FROM Vote v WHERE v.ratingValue IS NOT NULL GROUP BY v.survey.id")
    List<Object[]> countRatingAnswersGroupedBySurvey();
}
