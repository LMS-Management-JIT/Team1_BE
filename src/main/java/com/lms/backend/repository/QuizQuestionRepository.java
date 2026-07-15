package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.QuizQuestionEntity;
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
public class QuizQuestionRepository {

    private static final String COLLECTION_NAME = "quiz_questions";

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    public QuizQuestionEntity save(QuizQuestionEntity entity) {
        try {
            DocumentReference ref;

            if (entity.getId() == null) {
                ref = firestore().collection(COLLECTION_NAME).document();
                entity.setId(ref.getId());
                entity.setCreatedAt(LocalDateTime.now());
            } else {
                ref = firestore().collection(COLLECTION_NAME).document(entity.getId());
            }

            entity.setUpdatedAt(LocalDateTime.now());
            ref.set(toMap(entity)).get();
            return entity;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save quiz question", e);
        }
    }

    public QuizQuestionEntity findById(String id) {
        try {
            DocumentSnapshot snapshot = firestore().collection(COLLECTION_NAME).document(id).get().get();

            if (!snapshot.exists()) {
                return null;
            }

            return fromDocument(snapshot);

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find quiz question", e);
        }
    }

    public List<QuizQuestionEntity> findByLessonId(String lessonId) {
        try {
            List<QuizQuestionEntity> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("lesson_id", lessonId)
                    .whereEqualTo("deleted", false)
                    .get();

            for (DocumentSnapshot doc : future.get().getDocuments()) {
                list.add(fromDocument(doc));
            }

            list.sort((a, b) -> {
                Integer oa = a.getQuestionOrder();
                Integer ob = b.getQuestionOrder();
                if (oa == null) return 1;
                if (ob == null) return -1;
                return oa.compareTo(ob);
            });

            return list;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot get quiz questions by lesson", e);
        }
    }

    public void deleteById(String id) {
        try {
            firestore().collection(COLLECTION_NAME).document(id).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot delete quiz question", e);
        }
    }

    private Map<String, Object> toMap(QuizQuestionEntity entity) {
        Map<String, Object> map = new HashMap<>();

        map.put("lesson_id", entity.getLessonId());
        map.put("question_text", entity.getQuestionText());
        map.put("options", entity.getOptions());
        map.put("correct_option_index", entity.getCorrectOptionIndex());
        map.put("question_order", entity.getQuestionOrder());
        map.put("deleted", Boolean.TRUE.equals(entity.getDeleted()));
        map.put("created_at", toTimestamp(entity.getCreatedAt()));
        map.put("updated_at", toTimestamp(entity.getUpdatedAt()));

        return map;
    }

    @SuppressWarnings("unchecked")
    private QuizQuestionEntity fromDocument(DocumentSnapshot doc) {
        Long order = doc.getLong("question_order");
        Long correctIndex = doc.getLong("correct_option_index");

        return QuizQuestionEntity.builder()
                .id(doc.getId())
                .lessonId(doc.getString("lesson_id"))
                .questionText(doc.getString("question_text"))
                .options((List<String>) doc.get("options"))
                .correctOptionIndex(correctIndex == null ? null : correctIndex.intValue())
                .questionOrder(order == null ? null : order.intValue())
                .deleted(Boolean.TRUE.equals(doc.getBoolean("deleted")))
                .createdAt(toLocalDateTime(doc.getTimestamp("created_at")))
                .updatedAt(toLocalDateTime(doc.getTimestamp("updated_at")))
                .build();
    }

    private Timestamp toTimestamp(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Timestamp.of(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        if (timestamp == null) return null;
        return LocalDateTime.ofInstant(timestamp.toDate().toInstant(), ZoneId.systemDefault());
    }
}