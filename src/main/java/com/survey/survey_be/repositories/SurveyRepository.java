package com.survey.survey_be.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.survey.survey_be.entities.Survey;

public interface SurveyRepository extends JpaRepository<Survey, UUID>{
    List<Survey> findByStatus(String status);
    
    // Normally, Hibernate does this:
    // SELECT * FROM surveys (1 query)
    // SELECT * FROM questions WHERE survey_id = ? (N queries)
    // SELECT * FROM options WHERE question_id = ? (N*M queries)
    // This is the famous "N+1 problem".
    // Using     @EntityGraph(attributePaths = {"questions", "questions.options"}), Hibernate runs 
    // one single massive LEFT JOIN query that grabs everything
  @EntityGraph(attributePaths = {"questions", "questions.options"})
    List<Survey> findByStatusOrderByCreatedAtDesc(String status);
   @EntityGraph(attributePaths = {"questions", "questions.options"})
    List<Survey> findAllByOrderByCreatedAtDesc();
}
