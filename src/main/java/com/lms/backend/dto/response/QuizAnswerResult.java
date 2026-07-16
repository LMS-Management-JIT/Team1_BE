package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAnswerResult {

    private String questionId;
    private Integer selectedOptionIndex;
    private Integer correctOptionIndex; // trả về SAU khi đã nộp bài, để hiện đáp án đúng/sai
    private boolean correct;
}