package com.srgec.smartinterviewcoach.dto;

import lombok.Data;

@Data
public class AnswerRequest {
    private Long questionId;
    private String answer;
}