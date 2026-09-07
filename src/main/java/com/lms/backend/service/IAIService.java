package com.lms.backend.service;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.request.AIVideoAnalysisRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.dto.response.AIUsageResponse;
import com.lms.backend.dto.response.AIVideoAnalysisResponse;

public interface IAIService {

    /**
     * Chat với AI.
     */
    AIChatResponse chat(AIChatRequest request);

    AIUsageResponse getUsage(String topicId);

    AIVideoAnalysisResponse analyzeVideo(AIVideoAnalysisRequest request);

    byte[] loadVideo(String lessonId);

    /**
     * Tóm tắt bài học.
     */
    String summarize(String lessonId);
}
