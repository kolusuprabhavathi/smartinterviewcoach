package com.srgec.smartinterviewcoach.repository;  // CORRECT PACKAGE

import com.srgec.smartinterviewcoach.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByUserId(Long userId);
    List<Interview> findByUserIdAndStatus(Long userId, String status);
    List<Interview> findByUserIdAndInterviewType(Long userId, String interviewType);
    
    @Query("SELECT i FROM Interview i WHERE i.user.id = :userId ORDER BY i.createdAt DESC")
    List<Interview> findRecentInterviewsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT AVG(i.score) FROM Interview i WHERE i.user.id = :userId AND i.status = 'COMPLETED'")
    Double getAverageScoreByUserId(@Param("userId") Long userId);
    
    Optional<Interview> findById(Long id);
}