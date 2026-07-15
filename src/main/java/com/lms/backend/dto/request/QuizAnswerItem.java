package com.lms.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAnswerItem {

    @NotBlank(message = "questionId là bắt buộc")
    private String questionId;

    @NotNull(message = "selectedOptionIndex là bắt buộc")
    private Integer selectedOptionIndex;
}