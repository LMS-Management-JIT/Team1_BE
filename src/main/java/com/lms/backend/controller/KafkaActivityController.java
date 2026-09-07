package com.lms.backend.controller;

import com.lms.backend.event.UserActivityEvent;
import com.lms.backend.event.UserActivityProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kafka")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class KafkaActivityController {

    private final UserActivityProducer producer;

    @PostMapping("/lesson-completed")
    public ResponseEntity<String> notifyLessonCompleted(@RequestBody UserActivityEvent event) {
        // Chỉ ném vào Kafka rồi trả về OK liền (Non-blocking)
        producer.publishActivity(event);
        return ResponseEntity.ok("Event sent to Kafka successfully");
    }
}