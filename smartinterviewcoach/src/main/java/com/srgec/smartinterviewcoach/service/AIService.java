package com.srgec.smartinterviewcoach.service;

import org.springframework.stereotype.Service;

import com.srgec.smartinterviewcoach.entity.Feedback;
import com.srgec.smartinterviewcoach.entity.Question;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class AIService {
    private final Random random = new Random();

    public Map<String, Object> analyzeAnswer(Question question, String answer) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Simulate AI analysis with random scores
        int clarity = random.nextInt(5) + 5; // 5-10
        int relevance = random.nextInt(5) + 5;
        int confidence = random.nextInt(5) + 5;
        int technical = random.nextInt(5) + 5;
        int overall = (clarity + relevance + confidence + technical) / 4;
        
        analysis.put("clarityScore", clarity);
        analysis.put("relevanceScore", relevance);
        analysis.put("confidenceScore", confidence);
        analysis.put("technicalAccuracy", technical);
        analysis.put("overallScore", overall);
        analysis.put("strengths", "Clear communication and good structure");
        analysis.put("improvements", "Could provide more specific examples");
        analysis.put("detailedFeedback", "Your answer demonstrates good understanding. Consider adding more concrete examples to strengthen your response.");
        
        return analysis;
    }

    public String generateSummary(List<Feedback> feedbacks) {
        if (feedbacks == null || feedbacks.isEmpty()) {
            return "No feedback available.";
        }
        
        double avgScore = feedbacks.stream()
            .mapToDouble(Feedback::getOverallScore)
            .average()
            .orElse(0.0);
        
        return String.format("Interview completed with average score: %.2f/100. Total questions: %d. %s", 
            avgScore, 
            feedbacks.size(),
            avgScore >= 70 ? "Good performance!" : "Keep practicing!"
        );
    }
}