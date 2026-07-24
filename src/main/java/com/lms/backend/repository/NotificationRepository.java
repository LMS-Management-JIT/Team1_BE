package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class NotificationRepository {

    private static final String COLLECTION_NAME = "notifications";

    private final NotificationMapper notificationMapper;

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    public NotificationEntity save(NotificationEntity entity) {
        try {
            DocumentReference ref;

            if (entity.getId() == null) {
                ref = firestore().collection(COLLECTION_NAME).document();
                entity.setId(ref.getId());
            } else {
                ref = firestore().collection(COLLECTION_NAME).document(entity.getId());
            }

            ref.set(notificationMapper.toFirestoreMap(entity)).get();
            return entity;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save notification", e);
        }
    }

    // Danh sách thông báo của 1 học viên, mới nhất lên đầu, giới hạn số lượng để tránh tải cả lịch sử
    public List<NotificationEntity> findByStudentId(String studentId, int limit) {
        try {
            List<NotificationEntity> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .get();

            for (DocumentSnapshot doc : future.get().getDocuments()) {
                list.add(notificationMapper.fromDocument(doc));
            }

            list.sort(Comparator.comparing(
                    NotificationEntity::getCreatedAt,
                    Comparator.nullsLast(Comparator.reverseOrder())
            ));

            return limit > 0 && list.size() > limit ? list.subList(0, limit) : list;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot get notifications", e);
        }
    }

    public long countUnread(String studentId) {
        try {
            return firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("is_read", false)
                    .get()
                    .get()
                    .size();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot count unread notifications", e);
        }
    }

    public void markAsRead(String id) {
        try {
            firestore().collection(COLLECTION_NAME).document(id)
                    .update("is_read", true)
                    .get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot mark notification as read", e);
        }
    }

    // Đánh dấu đã đọc toàn bộ — dùng khi người dùng mở dropdown thông báo
    public void markAllAsRead(String studentId) {
        try {
            QuerySnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("is_read", false)
                    .get()
                    .get();

            WriteBatch batch = firestore().batch();
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                batch.update(doc.getReference(), "is_read", true);
            }
            batch.commit().get();

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot mark all notifications as read", e);
        }
    }
}
