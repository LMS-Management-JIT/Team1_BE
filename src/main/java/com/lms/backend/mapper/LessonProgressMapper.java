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

    // 1. CHUYỂN TỪ REQUEST SANG ENTITY
    public LessonProgressEntity toEntity(LessonProgressRequest request) {
        if (request == null) {
            return null;
        }

        LessonProgressEntity entity = new LessonProgressEntity();
        entity.setStudentId(request.getStudentId());
        entity.setLessonId(request.getLessonId());
        entity.setProgress(request.getProgress());
        entity.setCompleted(request.getCompleted());
        entity.setLastPosition(request.getLastPosition());
        return entity;
    }

    // 2. CHUYỂN TỪ ENTITY SANG RESPONSE (HÀM NÀY SERVICE ĐANG GỌI TỚI)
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

    // 3. CẬP NHẬT ENTITY
    public void updateEntityFromRequest(LessonProgressRequest request, LessonProgressEntity entity) {
        if (request == null || entity == null) {
            return;
        }

        entity.setStudentId(request.getStudentId());
        entity.setLessonId(request.getLessonId());
        entity.setProgress(request.getProgress());
        entity.setCompleted(request.getCompleted());
        entity.setLastPosition(request.getLastPosition());
    }

    // 4. MAP DỮ LIỆU ĐỂ LƯU XUỐNG FIREBASE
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

    public LessonProgressEntity fromDocument(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) {
            return null;
        }
      
        LessonProgressEntity entity = new LessonProgressEntity();
        entity.setId(doc.getId());

        // Bắt mọi định dạng tên (có gạch dưới hoặc không có gạch dưới)
        String sId = doc.getString("student_id") != null ? doc.getString("student_id") : doc.getString("studentId");
        entity.setStudentId(sId);

        String lId = doc.getString("lesson_id") != null ? doc.getString("lesson_id") : doc.getString("lessonId");
        entity.setLessonId(lId);

        Long progress = doc.getLong("progress");
        entity.setProgress(progress != null ? progress.intValue() : 0);

        Boolean completed = doc.getBoolean("completed");
        entity.setCompleted(completed != null ? completed : false);

        Long lastPos = doc.getLong("last_position") != null ? doc.getLong("last_position") : doc.getLong("lastPosition");
        entity.setLastPosition(lastPos != null ? lastPos.intValue() : 0);

        entity.setCompletedAt(toLocalDateTime(doc.getDate("completed_at")));
        entity.setCreatedAt(toLocalDateTime(doc.getDate("created_at")));
        entity.setUpdatedAt(toLocalDateTime(doc.getDate("updated_at")));

        return entity;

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

    // CÁC HÀM TIỆN ÍCH XỬ LÝ THỜI GIAN
    private Date toTimestamp(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
}
