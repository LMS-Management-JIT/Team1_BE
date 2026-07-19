package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.LessonProgressEntity;
import com.lms.backend.mapper.LessonProgressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class LessonProgressRepository {

    private static final String COLLECTION_NAME = "lesson_progress";
    private final LessonProgressMapper lessonProgressMapper;

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    // CREATE / UPDATE
    public LessonProgressEntity save(LessonProgressEntity entity) {

        try {

            DocumentReference ref;

            if (entity.getId() == null) {

                ref = firestore()
                        .collection(COLLECTION_NAME)
                        .document();

                entity.setId(ref.getId());

            } else {
                ref = firestore()
                        .collection(COLLECTION_NAME)
                        .document(entity.getId());
            }
            ref.set(lessonProgressMapper.toFirestoreMap(entity)).get();
            return entity;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save lesson progress", e);
        }
    }

    // GET ALL
    public List<LessonProgressEntity> findAll() {

        try {

            List<LessonProgressEntity> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = firestore()
                    .collection(COLLECTION_NAME)
                    .get();

            for (DocumentSnapshot doc : future.get().getDocuments()) {
                list.add(lessonProgressMapper.fromDocument(doc));
            }

            return list;

        } catch (InterruptedException | ExecutionException e) {

            throw new RuntimeException("Cannot get lesson progress", e);
        }
    }

    // FIND BY ID
    public LessonProgressEntity findById(String id) {

        try {

            DocumentSnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .document(id)
                    .get()
                    .get();

            if (!snapshot.exists()) {
                return null;
            }
            return lessonProgressMapper.fromDocument(snapshot);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find lesson progress", e);
        }
    }

    // DELETE
    public void deleteById(String id) {

        try {

            firestore()
                    .collection(COLLECTION_NAME)
                    .document(id)
                    .delete()
                    .get();

        } catch (InterruptedException | ExecutionException e) {

            throw new RuntimeException("Cannot delete lesson progress", e);
        }
    }

    // FIND BY STUDENT ID
    public List<LessonProgressEntity> findByStudentId(String studentId) {
        try {
            // Đổi "lesson_progress" thành tên Collection thực tế của bạn nếu khác nhé
            var query = firestore().collection("lesson_progress")
                    .whereEqualTo("student_id", studentId)
                    .get();

            List<LessonProgressEntity> list = new java.util.ArrayList<>();
            for (var doc : query.get().getDocuments()) {
                LessonProgressEntity entity = new LessonProgressEntity();
                entity.setId(doc.getId());
                
                // 🔥 Đọc thủ công y hệt như Mapper
                String sId = doc.getString("student_id") != null ? doc.getString("student_id") : doc.getString("studentId");
                entity.setStudentId(sId);
                
                String lId = doc.getString("lesson_id") != null ? doc.getString("lesson_id") : doc.getString("lessonId");
                entity.setLessonId(lId);
                
                Long progress = doc.getLong("progress");
                entity.setProgress(progress != null ? progress.intValue() : 0);
                
                Boolean completed = doc.getBoolean("completed");
                entity.setCompleted(completed != null ? completed : false);
                
                list.add(entity);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    // FIND BY STUDENT + LESSON
    public LessonProgressEntity findByStudentAndLesson(
            String studentId,
            String lessonId
    ) {

        try {

            QuerySnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("lesson_id", lessonId)
                    .get()
                    .get();

            if (snapshot.isEmpty()) {
                return null;
            }

            return lessonProgressMapper.fromDocument(snapshot.getDocuments().get(0));
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find lesson progress", e);
        }
    }
}