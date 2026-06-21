package com.srgec.smartinterviewcoach.repository;

import com.srgec.smartinterviewcoach.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByCategory(String category);
    List<Question> findByDifficultyLevel(String difficultyLevel);
    List<Question> findByCategoryAndDifficultyLevel(String category, String difficultyLevel);
    List<Question> findByIsActiveTrue();
    
    // ⭐ ADD THIS METHOD
    Question findByQuestionText(String questionText);
    
    @Query("SELECT q FROM Question q WHERE q.category = :category AND q.difficultyLevel = :difficulty AND q.isActive = true ORDER BY q.usageCount ASC")
    List<Question> findQuestionsForInterview(@Param("category") String category, @Param("difficulty") String difficulty);
    
    Optional<Question> findById(Long id);
}