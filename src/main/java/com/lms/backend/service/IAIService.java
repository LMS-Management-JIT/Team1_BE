package com.lms.backend.service;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.response.AIChatResponse;

public interface IAIService {

    /**
     * Chat với AI.
     */
    AIChatResponse chat(AIChatRequest request);

    /**
     * Tóm tắt bài học.
     */
    String summarize(String lessonId);
}