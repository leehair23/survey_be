package com.survey.survey_be.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.survey.survey_be.entities.Option;

@Repository 
public interface OptionRepository extends JpaRepository<Option, UUID> {
    // Spring Data JPA automatically implements basic methods like:
    // findById, save, delete, findAll, etc.
    Optional<Option> findByIdAndQuestionId(UUID id, UUID questionId);

}
