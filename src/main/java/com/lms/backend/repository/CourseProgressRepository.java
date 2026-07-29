package com.lms.backend.repository;

import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.CourseProgressEntity;
import org.springframework.stereotype.Repository;

import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
public class CourseProgressRepository {
    private static final String COLLECTION_NAME = "course_progress";

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    public CourseProgressEntity findByStudentAndCourse(String studentId, String courseId) throws ExecutionException, InterruptedException {
        QuerySnapshot snapshot = firestore().collection(COLLECTION_NAME)
                .whereEqualTo("student_id", studentId)
                .whereEqualTo("course_id", courseId)
                .limit(1)
                .get().get();
        if (snapshot.isEmpty()) return null;

        DocumentSnapshot doc = snapshot.getDocuments().get(0);
        return CourseProgressEntity.builder()
                .id(doc.getId())
                .studentId(doc.getString("student_id"))
                .courseId(doc.getString("course_id"))
                .progress(doc.getLong("progress") != null ? doc.getLong("progress").intValue() : 0)
                .totalLessons(doc.getLong("total_lessons") != null ? doc.getLong("total_lessons").intValue() : 0)
                .completedLessons(doc.getLong("completed_lessons") != null ? doc.getLong("completed_lessons").intValue() : 0)
                .build();
    }

    public void saveOrUpdate(CourseProgressEntity entity) throws ExecutionException, InterruptedException {
        DocumentReference ref;
        if (entity.getId() == null) {
            ref = firestore().collection(COLLECTION_NAME).document();
            entity.setId(ref.getId());
        } else {
            ref = firestore().collection(COLLECTION_NAME).document(entity.getId());
        }

        Map<String, Object> map = new HashMap<>();
        map.put("student_id", entity.getStudentId());
        map.put("course_id", entity.getCourseId());
        map.put("progress", entity.getProgress());
        map.put("total_lessons", entity.getTotalLessons());
        map.put("completed_lessons", entity.getCompletedLessons());
        map.put("updated_at", entity.getUpdatedAt() != null ? Date.from(entity.getUpdatedAt().atZone(ZoneId.systemDefault()).toInstant()) : null);

        ref.set(map, SetOptions.merge()).get();
    }
}