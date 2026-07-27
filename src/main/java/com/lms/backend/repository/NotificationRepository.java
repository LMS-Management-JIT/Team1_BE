package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class NotificationRepository {

    private final Firestore firestore;
    private final NotificationMapper notificationMapper;

    private static final String[] COLLECTIONS = {"system", "class", "attendance"};
    private static final String COLLECTION_NAME = "notifications";

    // --- Sub-collection inbox queries ---

    public List<Map<String, Object>> getMyInbox(String accountId) throws ExecutionException, InterruptedException {
        List<Map<String, Object>> result = new ArrayList<>();
        List<ApiFuture<QuerySnapshot>> futures = new ArrayList<>();

        // 1. Bắn 3 request lên Firestore song song
        for (String colName : COLLECTIONS) {
            ApiFuture<QuerySnapshot> future = firestore.collection("user_notifications")
                    .document(accountId)
                    .collection(colName)
                    .orderBy("created_at", Query.Direction.DESCENDING)
                    .limit(30)
                    .get();
            futures.add(future);
        }

        // 2. Gom kết quả
        for (int i = 0; i < COLLECTIONS.length; i++) {
            String colName = COLLECTIONS[i];
            QuerySnapshot snapshot = futures.get(i).get();

            for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
                Map<String, Object> item = new HashMap<>(doc.getData());
                item.put("id", doc.getId());
                item.put("collection", colName);
                result.add(item);
            }
        }

        // 3. Sắp xếp lại danh sách chung cuộc
        result.sort((a, b) -> {
            String timeA = (String) a.getOrDefault("created_at", "");
            String timeB = (String) b.getOrDefault("created_at", "");
            return timeB.compareTo(timeA);
        });

        // 4. Giới hạn 50 thông báo mới nhất
        if (result.size() > 50) {
            return result.subList(0, 50);
        }

        return result;
    }

    public void markAsRead(String accountId, String type, String notificationDocId) throws ExecutionException, InterruptedException {
        String collectionName = resolveCollectionName(type);

        firestore.collection("user_notifications")
                .document(accountId)
                .collection(collectionName)
                .document(notificationDocId)
                .update("is_read", true)
                .get();
    }

    public void markAllAsReadByAccount(String accountId) throws ExecutionException, InterruptedException {
        for (String colName : COLLECTIONS) {
            ApiFuture<QuerySnapshot> future = firestore.collection("user_notifications")
                    .document(accountId)
                    .collection(colName)
                    .whereEqualTo("is_read", false)
                    .get();

            List<QueryDocumentSnapshot> unreadDocs = future.get().getDocuments();
            if (unreadDocs.isEmpty()) continue;

            WriteBatch batch = firestore.batch();
            for (QueryDocumentSnapshot doc : unreadDocs) {
                batch.update(doc.getReference(), "is_read", true);
            }
            batch.commit().get();
        }
    }

    // --- Main notifications collection operations ---

    public NotificationEntity save(NotificationEntity entity) {
        try {
            DocumentReference ref;

            if (entity.getId() == null) {
                ref = firestore.collection(COLLECTION_NAME).document();
                entity.setId(ref.getId());
            } else {
                ref = firestore.collection(COLLECTION_NAME).document(entity.getId());
            }

            ref.set(notificationMapper.toFirestoreMap(entity)).get();
            return entity;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save notification", e);
        }
    }

    public List<NotificationEntity> findByStudentId(String studentId, int limit) {
        try {
            List<NotificationEntity> list = new ArrayList<>();

            ApiFuture<QuerySnapshot> future = firestore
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
            return firestore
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
            firestore.collection(COLLECTION_NAME).document(id)
                    .update("is_read", true)
                    .get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot mark notification as read", e);
        }
    }

    public void markAllAsRead(String studentId) {
        try {
            QuerySnapshot snapshot = firestore
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("student_id", studentId)
                    .whereEqualTo("is_read", false)
                    .get()
                    .get();

            WriteBatch batch = firestore.batch();
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                batch.update(doc.getReference(), "is_read", true);
            }
            batch.commit().get();

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot mark all notifications as read", e);
        }
    }

    // --- Helper methods ---

    private String resolveCollectionName(String type) {
        String normalized = type == null ? "" : type.toUpperCase();
        return switch (normalized) {
            case "SYSTEM" -> "system";
            case "CLASS" -> "class";
            case "ATTENDANCE" -> "attendance";
            default -> throw new IllegalArgumentException("Loại thông báo không hợp lệ: " + type);
        };
    }
}