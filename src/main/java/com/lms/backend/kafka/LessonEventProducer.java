package com.lms.backend.kafka;

import com.lms.backend.kafka.event.LessonCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LessonEventProducer {

    private static final String LESSON_COMPLETED_TOPIC = "lesson-completed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendLessonCompleted(LessonCompletedEvent event) {
        kafkaTemplate.send(LESSON_COMPLETED_TOPIC, event.studentId(), event);
    }
}
