package com.lms.backend.event;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserActivityEvent {
    private String studentId;
    private String lessonId;
    private String courseId;
    private int xpEarned;
}