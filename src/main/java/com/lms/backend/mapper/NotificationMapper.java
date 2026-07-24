package com.lms.backend.mapper;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.dto.request.NotificationCreateRequest;
import com.lms.backend.dto.response.NotificationResponse;
import com.lms.backend.entity.NotificationEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationMapper {

    public NotificationEntity toEntity(NotificationCreateRequest request) {

        if (request == null) {
            return null;
        }

        return NotificationEntity.builder()
                .studentId(request.getStudentId())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .refId(request.getRefId())
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public NotificationResponse toResponse(NotificationEntity entity) {

        if (entity == null) {
            return null;
        }

        return NotificationResponse.builder()
                .id(entity.getId())
                .studentId(entity.getStudentId())
                .type(entity.getType())
                .title(entity.getTitle())
                .message(entity.getMessage())
                .refId(entity.getRefId())
                .isRead(entity.getIsRead())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public Map<String, Object> toFirestoreMap(NotificationEntity entity) {

        if (entity == null) {
            return null;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("student_id", entity.getStudentId());
        map.put("type", entity.getType());
        map.put("title", entity.getTitle());
        map.put("message", entity.getMessage());
        map.put("ref_id", entity.getRefId());
        map.put("is_read", Boolean.TRUE.equals(entity.getIsRead()));
        map.put("created_at", toTimestamp(entity.getCreatedAt()));

        return map;
    }

    public NotificationEntity fromDocument(DocumentSnapshot doc) {

        if (doc == null || !doc.exists()) {
            return null;
        }

        return NotificationEntity.builder()
                .id(doc.getId())
                .studentId(doc.getString("student_id"))
                .type(doc.getString("type"))
                .title(doc.getString("title"))
                .message(doc.getString("message"))
                .refId(doc.getString("ref_id"))
                .isRead(Boolean.TRUE.equals(doc.getBoolean("is_read")))
                .createdAt(toLocalDateTime(doc.getTimestamp("created_at")))
                .build();
    }

    private Timestamp toTimestamp(LocalDateTime time) {
        if (time == null) return null;
        return Timestamp.of(Date.from(time.atZone(ZoneId.systemDefault()).toInstant()));
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) return null;
        return timestamp.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
