package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionPublicResponse {
    private String id;
    private String questionText;
    private List<String> options;
    private Integer questionOrder;
    private Integer correctOptionIndex; 
}