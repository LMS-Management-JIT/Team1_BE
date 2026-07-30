package com.lms.backend.controller;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.request.AIVideoAnalysisRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.dto.response.AIUsageResponse;
import com.lms.backend.dto.response.AIVideoAnalysisResponse;
import com.lms.backend.service.IAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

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

    @PostMapping("/video/analyze")
    public AIVideoAnalysisResponse analyzeVideo(@RequestBody AIVideoAnalysisRequest request) {
        return aiService.analyzeVideo(request);
    }

    @GetMapping(value = "/video/source/{lessonId}", produces = "video/mp4")
    public ResponseEntity<byte[]> videoSource(@PathVariable String lessonId) {
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("video/mp4"))
                .body(aiService.loadVideo(lessonId));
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
