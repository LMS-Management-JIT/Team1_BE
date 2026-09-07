package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.LessonSubmissionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class LessonSubmissionRepository {

    private static final String COLLECTION_NAME = "lesson_submissions";

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    public LessonSubmissionEntity save(LessonSubmissionEntity entity) {
        try {
            DocumentReference ref;

            if (entity.getId() == null) {
                ref = firestore().collection(COLLECTION_NAME).document();
                entity.setId(ref.getId());
            } else {
                ref = firestore().collection(COLLECTION_NAME).document(entity.getId());
            }

            ref.set(toMap(entity)).get();
            return entity;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save lesson submission", e);
        }
    }

    public LessonSubmissionEntity findById(String id) {
        try {
            DocumentSnapshot snapshot = firestore().collection(COLLECTION_NAME).document(id).get().get();

            if (!snapshot.exists()) {
                return null;
            }

            return fromDocument(snapshot);

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find lesson submission", e);
        }
    }

    // Tìm bài nộp gần nhất của 1 học viên cho 1 bài học (dùng để biết đã nộp chưa,
    // và để cho phép "nộp lại" ghi đè bản cũ thay vì tạo bản ghi trùng)
    public LessonSubmissionEntity findLatestByStudentAndLesson(String studentId, String lessonId) {
        try {
            QuerySnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("lesson_id", lessonId)
                    .whereEqualTo("deleted", false)
                    .get()
                    .get();

            if (snapshot.isEmpty()) {
                return null;
            }

            DocumentSnapshot latest = snapshot.getDocuments().stream()
                    .max((a, b) -> {
                        var ta = a.getTimestamp("submitted_at");
                        var tb = b.getTimestamp("submitted_at");
                        if (ta == null || tb == null) return 0;
                        return ta.compareTo(tb);
                    })
                    .orElse(snapshot.getDocuments().get(0));

            return fromDocument(latest);

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find submission by student and lesson", e);
        }
    }

    public List<LessonSubmissionEntity> findByStudentId(String studentId) {
        try {
            List<LessonSubmissionEntity> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("deleted", false)
                    .get();

            for (DocumentSnapshot doc : future.get().getDocuments()) {
                list.add(fromDocument(doc));
            }

            return list;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot get submissions by student", e);
        }
    }

    public void deleteById(String id) {
        try {
            firestore().collection(COLLECTION_NAME).document(id).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot delete lesson submission", e);
        }
    }

    private Map<String, Object> toMap(LessonSubmissionEntity entity) {
        Map<String, Object> map = new HashMap<>();

        map.put("student_id", entity.getStudentId());
        map.put("lesson_id", entity.getLessonId());
        map.put("file_name", entity.getFileName());
        map.put("public_id", entity.getPublicId());
        map.put("secure_url", entity.getSecureUrl());
        map.put("resource_type", entity.getResourceType());
        map.put("file_size", entity.getFileSize());
        map.put("content_type", entity.getContentType());
        map.put("deleted", Boolean.TRUE.equals(entity.getDeleted()));
        map.put("submitted_at", toTimestamp(entity.getSubmittedAt()));

        return map;
    }

    private LessonSubmissionEntity fromDocument(DocumentSnapshot doc) {
        return LessonSubmissionEntity.builder()
                .id(doc.getId())
                .studentId(doc.getString("student_id"))
                .lessonId(doc.getString("lesson_id"))
                .fileName(doc.getString("file_name"))
                .publicId(doc.getString("public_id"))
                .secureUrl(doc.getString("secure_url"))
                .resourceType(doc.getString("resource_type"))
                .fileSize(doc.getLong("file_size"))
                .contentType(doc.getString("content_type"))
                .deleted(Boolean.TRUE.equals(doc.getBoolean("deleted")))
                .submittedAt(toLocalDateTime(doc.getTimestamp("submitted_at")))
                .build();
    }

    private Date toTimestamp(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime toLocalDateTime(com.google.cloud.Timestamp timestamp) {
        if (timestamp == null) return null;
        return LocalDateTime.ofInstant(timestamp.toDate().toInstant(), ZoneId.systemDefault());
    }
}