package com.srgec.smartinterviewcoach.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    private Long id;
    private Long interviewId;
    private Long questionId;
    private Integer clarityScore;
    private Integer relevanceScore;
    private Integer confidenceScore;
    private Integer technicalAccuracy;
    private Integer overallScore;
    private String strengths;
    private String areasForImprovement;
    private String detailedFeedback;
    private String suggestedImprovements;
}