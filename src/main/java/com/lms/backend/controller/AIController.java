package com.lms.backend.controller;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.dto.response.AIUsageResponse;
import com.lms.backend.service.IAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AIController {

    private final IAIService aiService;

    /**
     * Chat với AI.
     */
    @PostMapping("/chat")
    public AIChatResponse chat(
            @RequestBody AIChatRequest request
    ) {

        return aiService.chat(request);
    }


    @GetMapping("/usage/{topicId}")
    public AIUsageResponse usage(@PathVariable String topicId) {
        return aiService.getUsage(topicId);
    }

    /**
     * Tóm tắt bài học.
     */
    @PostMapping("/summarize/{lessonId}")
    public String summarize(
            @PathVariable String lessonId
    ) {

        return aiService.summarize(lessonId);
    }
}