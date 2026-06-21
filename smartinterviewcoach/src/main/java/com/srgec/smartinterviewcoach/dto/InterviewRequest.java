package com.srgec.smartinterviewcoach.dto;

import lombok.Data;

@Data
public class InterviewRequest {
    private String title;
    private String interviewType;
    private String difficultyLevel;
    private Integer numberOfQuestions;
}