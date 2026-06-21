package com.srgec.smartinterviewcoach.controller;

import com.srgec.smartinterviewcoach.dto.AnswerRequest;
import com.srgec.smartinterviewcoach.dto.InterviewRequest;
import com.srgec.smartinterviewcoach.entity.Feedback;
import com.srgec.smartinterviewcoach.entity.Interview;
import com.srgec.smartinterviewcoach.service.InterviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {
    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/start")
    public ResponseEntity<?> startInterview(
            @AuthenticationPrincipal String email,
            @RequestBody InterviewRequest request) {
        try {
            System.out.println("=========================================");
            System.out.println("🔵 START INTERVIEW API CALLED");
            System.out.println("🔵 Email: " + email);
            System.out.println("🔵 Title: " + request.getTitle());
            System.out.println("🔵 Type: " + request.getInterviewType());
            System.out.println("🔵 Difficulty: " + request.getDifficultyLevel());
            System.out.println("🔵 Number of Questions: " + request.getNumberOfQuestions());
            System.out.println("=========================================");
            
            if (email == null || email.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Authentication failed");
                error.put("message", "User email not found in token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            Interview interview = interviewService.startInterview(email, request);
            System.out.println("✅ Interview created with ID: " + interview.getId());
            return ResponseEntity.ok(interview);
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to start interview");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/{interviewId}/answer")
public ResponseEntity<?> submitAnswer(
        @PathVariable Long interviewId,
        @RequestBody AnswerRequest request) {
    try {
        System.out.println("🔵 Submitting answer for interview: " + interviewId);
        Feedback feedback = interviewService.submitAnswer(interviewId, request);
        return ResponseEntity.ok(feedback);
    } catch (Exception e) {
        System.err.println("❌ Error: " + e.getMessage());
        e.printStackTrace();
        Map<String, String> error = new HashMap<>();
        error.put("error", "Failed to submit answer");
        error.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}

    @PostMapping("/{interviewId}/complete")
    public ResponseEntity<?> completeInterview(@PathVariable Long interviewId) {
        try {
            System.out.println("🔵 Completing interview: " + interviewId);
            Map<String, Object> result = interviewService.completeInterview(interviewId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to complete interview");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{interviewId}")
    public ResponseEntity<?> getInterview(@PathVariable Long interviewId) {
        try {
            System.out.println("🔵 Getting interview: " + interviewId);
            Interview interview = interviewService.getInterview(interviewId);
            return ResponseEntity.ok(interview);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Interview not found");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserInterviews(@AuthenticationPrincipal String email) {
        try {
            System.out.println("🔵 Getting interviews for user: " + email);
            List<Interview> interviews = interviewService.getUserInterviews(email);
            return ResponseEntity.ok(interviews);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to get interviews");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}