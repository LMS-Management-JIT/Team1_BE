package com.lms.backend.repository;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class NotificationRepository {

    private final Firestore firestore;
    private static final String[] COLLECTIONS = {"system", "class", "attendance"};

    public List<Map<String, Object>> getMyInbox(String accountId) throws ExecutionException, InterruptedException {
        List<Map<String, Object>> result = new ArrayList<>();

        // 1. Tạo danh sách chứa các luồng chạy bất đồng bộ
        List<ApiFuture<QuerySnapshot>> futures = new ArrayList<>();

        // 2. Bắn 3 request lên Firestore CÙNG MỘT LÚC (Không block ở đây)
        for (String colName : COLLECTIONS) {
            ApiFuture<QuerySnapshot> future = firestore.collection("user_notifications")
                    .document(accountId)
                    .collection(colName)
                    .orderBy("created_at", Query.Direction.DESCENDING)
                    .limit(30) // BẮT BUỘC CÓ: Chỉ lấy 30 cái mới nhất mỗi loại (tổng max 90 cái)
                    .get();
            futures.add(future);
        }

        // 3. Gom kết quả (Lúc này cả 3 luồng đều đã hoặc đang chạy song song rồi)
        for (int i = 0; i < COLLECTIONS.length; i++) {
            String colName = COLLECTIONS[i];
            // .get() ở đây sẽ rất nhanh vì dữ liệu đã được nạp song song, cộng thêm số lượng ít
            QuerySnapshot snapshot = futures.get(i).get();

            for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
                Map<String, Object> item = new HashMap<>(doc.getData());
                item.put("id", doc.getId());
                item.put("collection", colName); // Lưu lại collection để lúc update is_read dùng
                result.add(item);
            }
        }

        // 4. Sắp xếp lại danh sách chung cuộc (Giờ mảng này rất nhỏ, sort cực nhanh)
        result.sort((a, b) -> {
            String timeA = (String) a.getOrDefault("created_at", "");
            String timeB = (String) b.getOrDefault("created_at", "");
            return timeB.compareTo(timeA);
        });

        // Tùy chọn: Nếu muốn giới hạn chặt chẽ UI chỉ hiển thị đúng 50 thông báo mới nhất
        if (result.size() > 50) {
            return result.subList(0, 50);
        }

        return result;
    }
    // BỔ SUNG: đánh dấu 1 thông báo cụ thể là đã đọc
    public void markAsRead(String accountId, String type, String notificationDocId) throws ExecutionException, InterruptedException {
        String collectionName = resolveCollectionName(type);

        firestore.collection("user_notifications")
                .document(accountId)
                .collection(collectionName)
                .document(notificationDocId)
                .update("is_read", true)
                .get();
    }

    // BỔ SUNG: đánh dấu TẤT CẢ thông báo (cả 3 loại) của 1 account là đã đọc
    public void markAllAsRead(String accountId) throws ExecutionException, InterruptedException {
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
