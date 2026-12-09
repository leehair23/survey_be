package com.survey.survey_be.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.survey.survey_be.entities.Survey;
import com.survey.survey_be.entities.SurveyStatus;

import jakarta.transaction.Transactional;

public interface SurveyRepository extends JpaRepository<Survey, UUID>{    
    // Normally, Hibernate does this:
    // SELECT * FROM surveys (1 query)
    // SELECT * FROM questions WHERE survey_id = ? (N queries)
    // SELECT * FROM options WHERE question_id = ? (N*M queries)
    // This is the famous "N+1 problem".
    // Using     @EntityGraph(attributePaths = {"questions", "questions.options"}), Hibernate runs 
    // one single massive LEFT JOIN query that grabs everything
    @EntityGraph(attributePaths = {"questions", "questions.options"})
    List<Survey> findByStatusOrderByCreatedAtDesc(SurveyStatus status);
    @EntityGraph(attributePaths = {"questions", "questions.options"})
    List<Survey> findAllByOrderByCreatedAtDesc();

    @Modifying 
    @Transactional 
    // set nativeQuery to true to bypass Hibernate, directly send raw SQL to the database
    @Query(value = "DELETE FROM surveys WHERE deleted_at IS NOT NULL AND deleted_at < :cutoffDate", nativeQuery = true)
    void hardDeleteOldSoftDeletedSurveys(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Override
    Optional<Survey> findById(UUID id);   
}
