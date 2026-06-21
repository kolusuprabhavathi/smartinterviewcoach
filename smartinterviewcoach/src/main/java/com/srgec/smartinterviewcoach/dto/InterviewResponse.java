package com.srgec.smartinterviewcoach.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import com.srgec.smartinterviewcoach.entity.Question;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResponse {
    private Long id;
    private String title;
    private String interviewType;
    private String difficultyLevel;
    private String status;
    private Double score;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private List<Question> questions;
    private String feedbackSummary;
}