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
public class QuizQuestionResponse {

    private String id;
    private String lessonId;
    private String questionText;
    private List<String> options;
    private Integer correctOptionIndex; // ⚠️ CÓ đáp án đúng — không dùng khi học viên làm bài
    private Integer questionOrder;
}