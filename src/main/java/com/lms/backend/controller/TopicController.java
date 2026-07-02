package com.lms.backend.controller;

import com.lms.backend.dto.request.TopicRequest;
import com.lms.backend.dto.response.LessonResponse;
import com.lms.backend.dto.response.TopicSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import com.lms.backend.service.lTopicService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    @Autowired
    private lTopicService topicService;

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<TopicSummaryResponse>> getTopicsByModule(@PathVariable String moduleId) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(topicService.getTopicsByModule(moduleId));
    }

    @GetMapping("/{topicId}/lessons")
    public ResponseEntity<List<LessonResponse>> getLessonsByTopic(@PathVariable String topicId) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(topicService.getLessonsByTopic(topicId));
    }

    @GetMapping("/{topicId}")
    public ResponseEntity<TopicWithLessonsResponse> getTopicDetail(@PathVariable String topicId) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(topicService.getTopicDetail(topicId));
    }
}