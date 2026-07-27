package com.lms.backend.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.AiUsageEntity;
import com.lms.backend.entity.NotificationEntity;      
import com.lms.backend.entity.NotificationType;          
import com.lms.backend.mapper.NotificationMapper;         
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;                           

@Repository
@RequiredArgsConstructor
public class AiUsageRepository {

    private static final String COLLECTION_NAME = "ai_usage";
    private static final String NOTIFICATION_COLLECTION = "notifications";  

    private final NotificationMapper notificationMapper;  

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }


    /**
     * Quota AI dùng chung cho mọi lesson trong một topic.
     */
    public AiUsageEntity findByUserAndTopic(String userId, String topicId) {
        if (topicId == null || topicId.isBlank()) {
            throw new IllegalArgumentException("topicId is required");
        }

        String usageId = userId + "__" + topicId;
        try {
            DocumentSnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .document(usageId)
                    .get()
                    .get();

            if (snapshot.exists()) {
                AiUsageEntity usage = snapshot.toObject(AiUsageEntity.class);
                if (usage != null) {
                    usage.setId(usageId);
                    LocalDate today = LocalDate.now();
                    LocalDate lastReset = null;
                    try {
                        if (usage.getLastReset() != null) {
                            lastReset = LocalDate.parse(usage.getLastReset());
                        }
                    } catch (Exception ignored) {
                        // Dữ liệu cũ không hợp lệ sẽ được reset bên dưới.
                    }

                    if (lastReset == null) {
                        // Migrate document cũ: thêm ngày reset nhưng giữ nguyên số lượt đã dùng.
                        usage.setLastReset(today.toString());
                        save(usage);
                    } else if (lastReset.isBefore(today)) {
                        usage.setUsedCount(0);
                        usage.setLastReset(today.toString());
                        save(usage);
                    }
                    return usage;
                }
            }

            AiUsageEntity usage = AiUsageEntity.builder()
                    .id(usageId)
                    .userId(userId)
                    .topicId(topicId)
                    .usedCount(0)
                    .limit(5)
                    .lastReset(LocalDate.now().toString())
                    .build();
            save(usage);
            return usage;
        } catch (Exception e) {
            throw new RuntimeException("Cannot get AI usage for topic", e);
        }
    }

    /**
     * Lấy thông tin sử dụng AI (giới hạn 5 lượt / ngày).
     */
    public AiUsageEntity findByUserId(String userId) {

        try {

            DocumentSnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .document(userId)
                    .get()
                    .get();

            // Nếu chưa có bản ghi thì tạo mới với usedCount = 0, limit = 5 cho hôm nay
            if (!snapshot.exists()) {

                AiUsageEntity usage = AiUsageEntity.builder()
                        .id(userId)
                        .usedCount(0)
                        .limit(5)
                        .lastReset(LocalDate.now().toString())
                        .build();

                save(usage);

                return usage;
            }

            AiUsageEntity usage = snapshot.toObject(AiUsageEntity.class);

            if (usage == null) {
                AiUsageEntity fallback = AiUsageEntity.builder()
                        .id(userId)
                        .usedCount(0)
                        .limit(5)
                        .lastReset(LocalDate.now().toString())
                        .build();
                save(fallback);
                return fallback;
            }

            // ----- Reset lượt theo ngày -----
            LocalDate today = LocalDate.now();
            try {
                LocalDate lastResetDate = usage.getLastReset() != null
                        ? LocalDate.parse(usage.getLastReset())
                        : null;

                // Nếu chưa có lastReset hoặc lastReset < hôm nay → reset lượt
                if (lastResetDate == null || lastResetDate.isBefore(today)) {
                    boolean wasAtLimit = usage.getUsedCount() >= usage.getLimit();

                    usage.setUsedCount(0);
                    usage.setLastReset(today.toString());
                    save(usage);

                    if (wasAtLimit) {                        
                        notifyQuotaReset(userId, usage.getLimit());
                    }
                }

            } catch (Exception e) {

                usage.setUsedCount(0);
                usage.setLastReset(today.toString());
                save(usage);
            }

            return usage;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Cannot get AI usage",
                    e
            );
        }
    }

    /**
     * Lưu số lượt sử dụng AI.
     */
    public void save(AiUsageEntity usage) {

        try {

            firestore()
                    .collection(COLLECTION_NAME)
                    .document(usage.getId())
                    .set(usage)
                    .get();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Cannot save AI usage",
                    e
            );
        }
    }
    
    private void notifyQuotaReset(String userId, int dailyLimit) {
        try {
            NotificationEntity notification = NotificationEntity.builder()
                    .studentId(userId)
                    .type(NotificationType.AI_QUOTA_RESET)
                    .title("Lượt hỏi AI đã được làm mới!")
                    .message("Bạn có thêm " + dailyLimit + " lượt hỏi AI trợ giảng cho hôm nay.")
                    .refId(null)
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            firestore().collection(NOTIFICATION_COLLECTION)
                    .document()
                    .set(notificationMapper.toFirestoreMap(notification))
                    .get();

        } catch (Exception e) {
            // Không throw ra ngoài — lỗi ghi thông báo không được phép làm hỏng luồng chat AI chính
            System.err.println("Không thể tạo thông báo AI_QUOTA_RESET cho " + userId + ": " + e.getMessage());
        }
    }
}
