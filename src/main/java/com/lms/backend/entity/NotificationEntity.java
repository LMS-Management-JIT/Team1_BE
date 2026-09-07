package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEntity {

    @DocumentId
    private String id;

    // Người nhận thông báo — dùng studentId để đồng bộ với các entity khác
    // (LessonProgressEntity, RankEntity... đều khoá theo studentId, không phải accountId)
    @PropertyName("student_id")
    private String studentId;

    // XP_EARNED, RANK_UP, SUBMISSION_GRADED, CLASS_ADDED, LESSON_PUBLISHED, LESSON_REMINDER
    @PropertyName("type")
    private String type;

    @PropertyName("title")
    private String title;

    @PropertyName("message")
    private String message;

    // id tham chiếu tuỳ theo "type" (lessonId, topicId, classId, submissionId...)
    // để Frontend biết điều hướng tới đâu khi người dùng bấm vào thông báo
    @PropertyName("ref_id")
    private String refId;

    @PropertyName("is_read")
    private Boolean isRead;

    @PropertyName("created_at")
    private LocalDateTime createdAt;
}
