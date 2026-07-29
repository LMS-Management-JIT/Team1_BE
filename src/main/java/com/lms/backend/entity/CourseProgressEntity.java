package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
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
public class CourseProgressEntity {
    @DocumentId
    private String id;

    @PropertyName("student_id")
    private String studentId;

    @PropertyName("course_id")
    private String courseId;

    private Integer progress;

    @PropertyName("total_lessons")
    private Integer totalLessons;

    @PropertyName("completed_lessons")
    private Integer completedLessons;

    @Exclude
    private LocalDateTime updatedAt;
}