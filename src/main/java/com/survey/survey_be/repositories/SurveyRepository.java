package com.survey.survey_be.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.survey.survey_be.entities.Survey;

public interface SurveyRepository extends JpaRepository<Survey, UUID>{
    List<Survey> findByStatus(String status);

}
