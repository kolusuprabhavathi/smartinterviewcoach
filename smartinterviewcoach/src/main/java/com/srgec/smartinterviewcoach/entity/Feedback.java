package com.srgec.smartinterviewcoach.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "feedback")
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "interview_id", nullable = false)
    private Interview interview;
    
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;
    
    @Column
    private Integer clarityScore;
    
    @Column
    private Integer relevanceScore;
    
    @Column
    private Integer confidenceScore;
    
    @Column
    private Integer technicalAccuracy;
    
    @Column
    private Integer overallScore;
    
    @Column(columnDefinition = "TEXT")
    private String strengths;
    
    @Column(columnDefinition = "TEXT")
    private String areasForImprovement;
    
    @Column(columnDefinition = "TEXT")
    private String detailedFeedback;
    
    @Column(columnDefinition = "TEXT")
    private String suggestedImprovements;
    
    @Column
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}