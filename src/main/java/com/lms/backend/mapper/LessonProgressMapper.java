package com.lms.backend.mapper;

import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.dto.request.LessonProgressRequest;
import com.lms.backend.dto.response.LessonProgressResponse;
import com.lms.backend.entity.LessonProgressEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class LessonProgressMapper {

    public LessonProgressEntity toEntity(LessonProgressRequest request) {

        if (request == null) {
            return null;
        }

        return LessonProgressEntity.builder()
                .studentId(request.getStudentId())
                .lessonId(request.getLessonId())
                .progress(request.getProgress())
                .completed(request.getCompleted())
                .lastPosition(request.getLastPosition())
                .build();
    }

    public LessonProgressResponse toResponse(LessonProgressEntity entity) {

        if (entity == null) {
            return null;
        }

        return LessonProgressResponse.builder()
                .id(entity.getId())
                .studentId(entity.getStudentId())
                .lessonId(entity.getLessonId())
                .progress(entity.getProgress())
                .completed(entity.getCompleted())
                .lastPosition(entity.getLastPosition())
                .completedAt(entity.getCompletedAt())
                .build();
    }

    public void updateEntityFromRequest(
            LessonProgressRequest request,
            LessonProgressEntity entity
    ) {

        if (request == null || entity == null) {
            return;
        }

        entity.setStudentId(request.getStudentId());
        entity.setLessonId(request.getLessonId());
        entity.setProgress(request.getProgress());
        entity.setCompleted(request.getCompleted());
        entity.setLastPosition(request.getLastPosition());
    }

    public Map<String, Object> toFirestoreMap(LessonProgressEntity entity) {

        if (entity == null) {
            return null;
        }

        Map<String, Object> map = new HashMap<>();

        map.put("student_id", entity.getStudentId());
        map.put("lesson_id", entity.getLessonId());
        map.put("progress", entity.getProgress());
        map.put("completed", entity.getCompleted());
        map.put("last_position", entity.getLastPosition());
        map.put("completed_at", toTimestamp(entity.getCompletedAt()));
        map.put("created_at", toTimestamp(entity.getCreatedAt()));
        map.put("updated_at", toTimestamp(entity.getUpdatedAt()));
        return map;
    }

    // ⚠️ SỬA: trước đây dùng doc.toObject(LessonProgressEntity.class) — cách này ĐỌC SAI,
    // Firestore không map được các field có @PropertyName qua auto-mapping (xem log WARN
    // "No setter/field for completed/student_id/lesson_id found..."), khiến "completed"
    // LUÔN đọc ra null/false dù dữ liệu lưu đúng "true" — đây là lý do sidebar không lên xanh.
    // Sửa bằng cách đọc thủ công từng field, giống các mapper khác trong project.
    public LessonProgressEntity fromDocument(DocumentSnapshot doc) {

        if (doc == null || !doc.exists()) {
            return null;
        }

        Long progress = doc.getLong("progress");
        Long lastPosition = doc.getLong("last_position");

        return LessonProgressEntity.builder()
                .id(doc.getId())
                .studentId(doc.getString("student_id"))
                .lessonId(doc.getString("lesson_id"))
                .progress(progress == null ? null : progress.intValue())
                .completed(doc.getBoolean("completed"))
                .lastPosition(lastPosition == null ? null : lastPosition.intValue())
                .completedAt(toLocalDateTime(doc.getDate("completed_at")))
                .createdAt(toLocalDateTime(doc.getDate("created_at")))
                .updatedAt(toLocalDateTime(doc.getDate("updated_at")))
                .build();
    }

    private Date toTimestamp(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }

        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()
        );
    }

    private LocalDateTime toLocalDateTime(Date date) {

        if (date == null) {
            return null;
        }

        return LocalDateTime.ofInstant(
                date.toInstant(),
                ZoneId.systemDefault()
        );
    }
}
