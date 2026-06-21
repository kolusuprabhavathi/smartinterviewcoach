package com.srgec.smartinterviewcoach.service;

import com.srgec.smartinterviewcoach.entity.Question;
import com.srgec.smartinterviewcoach.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> generateQuestions(String interviewType, String difficultyLevel, int count) {
        try {
            System.out.println("Generating questions for: " + interviewType + ", " + difficultyLevel + ", count: " + count);
            List<Question> questions = new ArrayList<>();
            
            // Generate sample questions based on type
            if ("TECHNICAL".equalsIgnoreCase(interviewType)) {
                questions.add(createSampleQuestion("JAVA", difficultyLevel, 
                    "Explain the difference between == and .equals() in Java?", 
                    "== compares object references while .equals() compares content."));
                
                questions.add(createSampleQuestion("SPRING_BOOT", difficultyLevel,
                    "What is dependency injection and how does Spring implement it?",
                    "Dependency injection is a design pattern where objects receive their dependencies from an external source."));
                
                questions.add(createSampleQuestion("MICROSERVICES", difficultyLevel,
                    "What are the benefits and challenges of microservices architecture?",
                    "Benefits: scalability, independent deployment, technology diversity."));
            } else if ("BEHAVIORAL".equalsIgnoreCase(interviewType)) {
                questions.add(createSampleQuestion("BEHAVIORAL", difficultyLevel,
                    "Tell me about a time you faced a challenging problem and how you solved it.",
                    "Use the STAR method: Situation, Task, Action, Result."));
                
                questions.add(createSampleQuestion("BEHAVIORAL", difficultyLevel,
                    "How do you handle conflicts within a team?",
                    "I believe in open communication and finding common ground."));
            } else {
                // General questions
                questions.add(createSampleQuestion("GENERAL", difficultyLevel,
                    "What are your greatest strengths and weaknesses?",
                    "I'm a quick learner, detail-oriented, and work well in teams."));
                
                questions.add(createSampleQuestion("GENERAL", difficultyLevel,
                    "Where do you see yourself in 5 years?",
                    "I see myself growing in my role and taking on more responsibilities."));
            }
            
            // Ensure we have at least one question
            if (questions.isEmpty()) {
                questions.add(createSampleQuestion("GENERAL", difficultyLevel,
                    "Tell me about yourself.",
                    "I'm a passionate developer with experience in building applications."));
            }
            
            System.out.println("Generated " + questions.size() + " questions");
            return questions.subList(0, Math.min(count, questions.size()));
        } catch (Exception e) {
            System.err.println("❌ Error generating questions: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate questions: " + e.getMessage());
        }
    }

    private Question createSampleQuestion(String category, String difficulty, String questionText, String sampleAnswer) {
        Question question = new Question();
        question.setCategory(category);
        question.setDifficultyLevel(difficulty);
        question.setQuestionText(questionText);
        question.setSampleAnswer(sampleAnswer);
        question.setIsActive(true);
        question.setCreatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        question.setTimeAllowedSeconds(120);
        question.setUsageCount(0);
        return question;
    }

    public Question getQuestion(Long questionId) {
        return questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found with id: " + questionId));
    }

    public List<Question> getQuestionsByCategory(String category) {
        return questionRepository.findByCategory(category);
    }

    public List<Question> getQuestionsByDifficulty(String difficulty) {
        return questionRepository.findByDifficultyLevel(difficulty);
    }
    public Question createQuestion(Question question) {
    question.setCreatedAt(LocalDateTime.now());
    question.setUpdatedAt(LocalDateTime.now());
    question.setIsActive(true);
    question.setUsageCount(0);
    return questionRepository.save(question);
}
public Question saveQuestion(Question question) {
    return questionRepository.save(question);
}


}