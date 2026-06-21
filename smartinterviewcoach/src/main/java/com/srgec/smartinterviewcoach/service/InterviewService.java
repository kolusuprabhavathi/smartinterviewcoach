package com.srgec.smartinterviewcoach.service;

import com.srgec.smartinterviewcoach.dto.AnswerRequest;
import com.srgec.smartinterviewcoach.dto.InterviewRequest;
import com.srgec.smartinterviewcoach.entity.Feedback;
import com.srgec.smartinterviewcoach.entity.Interview;
import com.srgec.smartinterviewcoach.entity.Question;
import com.srgec.smartinterviewcoach.entity.User;
import com.srgec.smartinterviewcoach.repository.InterviewRepository;
import com.srgec.smartinterviewcoach.repository.FeedbackRepository;
import com.srgec.smartinterviewcoach.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final FeedbackRepository feedbackRepository;
    private final QuestionRepository questionRepository;
    private final QuestionService questionService;
    private final UserService userService;
    private final AIService aiService;

    // ✅ CONSTRUCTOR WITH ALL DEPENDENCIES
    public InterviewService(
            InterviewRepository interviewRepository, 
            FeedbackRepository feedbackRepository,
            QuestionRepository questionRepository,
            QuestionService questionService,
            UserService userService,
            AIService aiService) {
        this.interviewRepository = interviewRepository;
        this.feedbackRepository = feedbackRepository;
        this.questionRepository = questionRepository;
        this.questionService = questionService;
        this.userService = userService;
        this.aiService = aiService;
    }

    public Interview startInterview(String email, InterviewRequest request) {
        try {
            System.out.println("=========================================");
            System.out.println("📝 STARTING INTERVIEW");
            System.out.println("Email: " + email);
            System.out.println("Title: " + request.getTitle());
            System.out.println("Type: " + request.getInterviewType());
            System.out.println("Difficulty: " + request.getDifficultyLevel());
            System.out.println("Questions: " + request.getNumberOfQuestions());
            System.out.println("=========================================");
            
            User user = userService.getUserByEmail(email);
            System.out.println("✅ User found: " + user.getEmail() + " (ID: " + user.getId() + ")");
            
            int numQuestions = request.getNumberOfQuestions() != null ? request.getNumberOfQuestions() : 3;
            List<Question> questions = questionService.generateQuestions(
                request.getInterviewType(),
                request.getDifficultyLevel(),
                numQuestions
            );
            System.out.println("✅ Questions generated: " + questions.size());
            
            // ⭐ SAVE QUESTIONS TO DATABASE
            List<Question> savedQuestions = new ArrayList<>();
            for (Question q : questions) {
                // Check if question already exists in database
                Question existingQuestion = questionRepository.findByQuestionText(q.getQuestionText());
                if (existingQuestion != null) {
                    savedQuestions.add(existingQuestion);
                    System.out.println("✅ Question already exists: " + existingQuestion.getId());
                } else {
                    Question savedQ = questionRepository.save(q);
                    savedQuestions.add(savedQ);
                    System.out.println("✅ New question saved with ID: " + savedQ.getId());
                }
            }
            System.out.println("✅ All questions saved: " + savedQuestions.size());
            
            Interview interview = new Interview();
            interview.setUser(user);
            interview.setTitle(request.getTitle());
            interview.setInterviewType(request.getInterviewType());
            interview.setDifficultyLevel(request.getDifficultyLevel());
            interview.setStatus("IN_PROGRESS");
            interview.setStartedAt(LocalDateTime.now());
            interview.setCreatedAt(LocalDateTime.now());
            interview.setUpdatedAt(LocalDateTime.now());
            
            // Store questions as string (for display)
            StringBuilder questionsStr = new StringBuilder();
            for (int i = 0; i < savedQuestions.size(); i++) {
                Question q = savedQuestions.get(i);
                String questionText = q.getQuestionText() != null ? q.getQuestionText() : "Question " + (i + 1);
                questionsStr.append(i + 1).append(". ").append(questionText);
                if (i < savedQuestions.size() - 1) {
                    questionsStr.append("\n");
                }
            }
            interview.setQuestions(questionsStr.toString());
            interview.setDurationMinutes(savedQuestions.size() * 10);
            
            Interview savedInterview = interviewRepository.save(interview);
            System.out.println("✅ Interview saved with ID: " + savedInterview.getId());
            System.out.println("=========================================");
            
            return savedInterview;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR in startInterview: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to start interview: " + e.getMessage());
        }
    }

    public Feedback submitAnswer(Long interviewId, AnswerRequest request) {
        try {
            System.out.println("=========================================");
            System.out.println("📝 SUBMITTING ANSWER");
            System.out.println("Interview ID: " + interviewId);
            System.out.println("Question ID: " + request.getQuestionId());
            System.out.println("Answer: " + request.getAnswer());
            System.out.println("=========================================");
            
            Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found with id: " + interviewId));
            System.out.println("✅ Interview found: " + interview.getTitle());
            
            Question question = questionService.getQuestion(request.getQuestionId());
            System.out.println("✅ Question found: " + question.getQuestionText());
            
            Map<String, Object> analysis = aiService.analyzeAnswer(question, request.getAnswer());
            System.out.println("✅ AI Analysis completed");
            
            Feedback feedback = new Feedback();
            feedback.setInterview(interview);
            feedback.setQuestion(question);
            feedback.setClarityScore((Integer) analysis.get("clarityScore"));
            feedback.setRelevanceScore((Integer) analysis.get("relevanceScore"));
            feedback.setConfidenceScore((Integer) analysis.get("confidenceScore"));
            feedback.setTechnicalAccuracy((Integer) analysis.get("technicalAccuracy"));
            feedback.setOverallScore((Integer) analysis.get("overallScore"));
            feedback.setStrengths((String) analysis.get("strengths"));
            feedback.setAreasForImprovement((String) analysis.get("improvements"));
            feedback.setDetailedFeedback((String) analysis.get("detailedFeedback"));
            feedback.setCreatedAt(LocalDateTime.now());
            
            Feedback savedFeedback = feedbackRepository.save(feedback);
            System.out.println("✅ Feedback saved with ID: " + savedFeedback.getId());
            
            String currentAnswers = interview.getAnswers();
            String newAnswer = "Q" + question.getId() + ": " + request.getAnswer() + "\n";
            if (currentAnswers == null || currentAnswers.isEmpty()) {
                interview.setAnswers(newAnswer);
            } else {
                interview.setAnswers(currentAnswers + newAnswer);
            }
            interview.setUpdatedAt(LocalDateTime.now());
            interviewRepository.save(interview);
            
            System.out.println("✅ Interview updated with answer");
            System.out.println("=========================================");
            
            return savedFeedback;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR in submitAnswer: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to submit answer: " + e.getMessage());
        }
    }

    public Map<String, Object> completeInterview(Long interviewId) {
        try {
            System.out.println("=========================================");
            System.out.println("📝 COMPLETING INTERVIEW");
            System.out.println("Interview ID: " + interviewId);
            System.out.println("=========================================");
            
            Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found with id: " + interviewId));
            
            interview.setStatus("COMPLETED");
            interview.setCompletedAt(LocalDateTime.now());
            interview.setUpdatedAt(LocalDateTime.now());
            
            List<Feedback> feedbacks = feedbackRepository.findByInterviewId(interviewId);
            System.out.println("✅ Found " + feedbacks.size() + " feedbacks");
            
            double avgScore = feedbacks.stream()
                .mapToDouble(Feedback::getOverallScore)
                .average()
                .orElse(0.0);
            interview.setScore(avgScore);
            System.out.println("✅ Average score: " + avgScore);
            
            String summary = aiService.generateSummary(feedbacks);
            interview.setFeedbackSummary(summary);
            System.out.println("✅ Summary generated");
            
            interviewRepository.save(interview);
            System.out.println("✅ Interview completed");
            System.out.println("=========================================");
            
            Map<String, Object> response = new HashMap<>();
            response.put("summary", summary);
            response.put("score", avgScore);
            response.put("feedbacks", feedbacks);
            return response;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR in completeInterview: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to complete interview: " + e.getMessage());
        }
    }

    public Interview getInterview(Long interviewId) {
        return interviewRepository.findById(interviewId)
            .orElseThrow(() -> new RuntimeException("Interview not found with id: " + interviewId));
    }

    public List<Interview> getUserInterviews(String email) {
        try {
            User user = userService.getUserByEmail(email);
            return interviewRepository.findByUserId(user.getId());
        } catch (Exception e) {
            System.err.println("❌ ERROR in getUserInterviews: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to get user interviews: " + e.getMessage());
        }
    }
}