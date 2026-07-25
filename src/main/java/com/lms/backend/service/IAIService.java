package com.lms.backend.service;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.dto.response.AIUsageResponse;

public interface IAIService {

    /**
     * Chat với AI.
     */
    AIChatResponse chat(AIChatRequest request);

    AIUsageResponse getUsage(String topicId);

    /**
     * Tóm tắt bài học.
     */
    String summarize(String lessonId);
}