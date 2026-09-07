package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response trả về cho frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIChatResponse {

    /**
     * Nội dung AI trả lời.
     */
    private String answer;

    /**
     * Số lượt còn lại trong ngày.
     */
    private int remainingPrompts;
}