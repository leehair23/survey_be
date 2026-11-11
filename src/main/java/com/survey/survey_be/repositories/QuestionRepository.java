package com.survey.survey_be.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.survey.survey_be.entities.Question;

@Repository 
public interface QuestionRepository extends JpaRepository<Question, UUID> {
    // Spring Data JPA automatically implements basic methods like:
    // findById, save, delete, findAll, etc.
}
