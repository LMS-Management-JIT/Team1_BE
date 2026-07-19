package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// BỎ @Data ĐI ĐỂ TRÁNH XUNG ĐỘT MAPPING VỚI FIREBASE
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonProgressEntity {

    private String id;
    private String studentId;
    private String lessonId;
    private Integer progress;
    private Boolean completed;
    private LocalDateTime completedAt;
    private Integer lastPosition;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;

    @DocumentId
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    @PropertyName("student_id")
    public String getStudentId() { return studentId; }
    @PropertyName("student_id")
    public void setStudentId(String studentId) { this.studentId = studentId; }

    @PropertyName("lesson_id")
    public String getLessonId() { return lessonId; }
    @PropertyName("lesson_id")
    public void setLessonId(String lessonId) { this.lessonId = lessonId; }

    @PropertyName("progress")
    public Integer getProgress() { return progress; }
    @PropertyName("progress")
    public void setProgress(Integer progress) { this.progress = progress; }

    @PropertyName("completed")
    public Boolean getCompleted() { return completed; }
    @PropertyName("completed")
    public void setCompleted(Boolean completed) { this.completed = completed; }

    @PropertyName("completed_at")
    public LocalDateTime getCompletedAt() { return completedAt; }
    @PropertyName("completed_at")
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @PropertyName("last_position")
    public Integer getLastPosition() { return lastPosition; }
    @PropertyName("last_position")
    public void setLastPosition(Integer lastPosition) { this.lastPosition = lastPosition; }

    @Exclude
    public LocalDateTime getCreatedAt() { return createdAt; }
    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Exclude
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PropertyName("deleted")
    public Boolean getDeleted() { return deleted; }
    @PropertyName("deleted")
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }
}