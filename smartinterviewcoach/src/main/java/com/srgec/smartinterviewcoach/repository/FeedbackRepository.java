package com.srgec.smartinterviewcoach.repository;  // CORRECT PACKAGE

import com.srgec.smartinterviewcoach.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByInterviewId(Long interviewId);
    List<Feedback> findByQuestionId(Long questionId);
    
    @Query("SELECT f FROM Feedback f WHERE f.interview.id = :interviewId ORDER BY f.createdAt ASC")
    List<Feedback> findByInterviewIdOrderByCreatedAt(@Param("interviewId") Long interviewId);
    
    @Query("SELECT AVG(f.overallScore) FROM Feedback f WHERE f.interview.user.id = :userId")
    Double getAverageOverallScoreByUserId(@Param("userId") Long userId);
}