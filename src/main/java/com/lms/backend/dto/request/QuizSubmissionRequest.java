package com.lms.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizSubmissionRequest {

    @NotBlank(message = "studentId là bắt buộc")
    private String studentId;

    @NotBlank(message = "lessonId là bắt buộc")
    private String lessonId;

    @NotEmpty(message = "Cần ít nhất 1 câu trả lời")
    @Valid
    private List<QuizAnswerItem> answers;
}