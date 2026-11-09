package com.survey.survey_be.services;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.survey.survey_be.repositories.SurveyRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

/**
 * SurveyCleanupService is a background cronjob that will purge old data that are soft deleted 
 * The time schedule is set to be 2AM everyday, but it could be extended to at least for every 3 or 7 days 
 */
@Service 
@Slf4j 
public class SurveyCleanupService {
    private final SurveyRepository surveyRepository;
    
    public SurveyCleanupService(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
    }

    // Runs every day at 2:00 AM
    @Scheduled(cron = "0 0 2 * * ?") 
    @Transactional 
    public void purgeOldSoftDeletedSurveys() {
        // Set the retention period (e.g., 24 hours ago)
        LocalDateTime cutoffDate = LocalDateTime.now().minusHours(24);
        // Call the repository method to perform the hard delete
        surveyRepository.hardDeleteOldSoftDeletedSurveys(cutoffDate);
        log.info("Soft deleted surveys are collected and removed: {}");  
    }
}
