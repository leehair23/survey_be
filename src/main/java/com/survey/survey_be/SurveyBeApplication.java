package com.survey.survey_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Enable cronjob
public class SurveyBeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SurveyBeApplication.class, args);
	}

}
