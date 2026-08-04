package com.lms.backend.kafka.event;

import java.time.LocalDateTime;

public record LessonCompletedEvent(
        String eventId,
        String studentId,
        String lessonId,
        LocalDateTime completedAt
) {
}
