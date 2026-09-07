package com.lms.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionRequest {

    @NotBlank(message = "lessonId là bắt buộc")
    private String lessonId;

    @NotBlank(message = "Nội dung câu hỏi là bắt buộc")
    private String questionText;

    @NotEmpty(message = "Danh sách đáp án không được để trống")
    private List<String> options;

    @NotNull(message = "correctOptionIndex là bắt buộc")
    @Min(value = 0, message = "correctOptionIndex phải >= 0")
    private Integer correctOptionIndex;

    @NotNull(message = "questionOrder là bắt buộc")
    @Min(value = 1, message = "questionOrder phải > 0")
    private Integer questionOrder;
}