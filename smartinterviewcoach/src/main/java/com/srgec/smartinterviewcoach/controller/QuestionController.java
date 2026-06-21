package com.srgec.smartinterviewcoach.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.srgec.smartinterviewcoach.entity.Question;
import com.srgec.smartinterviewcoach.service.QuestionService;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(questionService.getQuestionsByCategory(category));
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<Question>> getQuestionsByDifficulty(@PathVariable String difficulty) {
        return ResponseEntity.ok(questionService.getQuestionsByDifficulty(difficulty));
    }

    @GetMapping("/{id}")
public ResponseEntity<?> getQuestionById(@PathVariable Long id) {
    try {
        Question question = questionService.getQuestion(id);
        return ResponseEntity.ok(question);
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Question not found: " + e.getMessage());
    }
}
}