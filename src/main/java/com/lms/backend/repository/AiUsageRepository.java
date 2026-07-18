package com.lms.backend.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.AiUsageEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public class AiUsageRepository {

    private static final String COLLECTION_NAME = "ai_usage";

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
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
                // Phòng trường hợp dữ liệu bị null, tạo lại bản ghi
                usage = AiUsageEntity.builder()
                        .id(userId)
                        .usedCount(0)
                        .limit(5)
                        .lastReset(LocalDate.now().toString())
                        .build();
                save(usage);
                return usage;
            }

            // ----- Reset lượt theo ngày -----
            LocalDate today = LocalDate.now();
            try {
                LocalDate lastResetDate = usage.getLastReset() != null
                        ? LocalDate.parse(usage.getLastReset())
                        : null;

                // Nếu chưa có lastReset hoặc lastReset < hôm nay → reset lượt
                if (lastResetDate == null || lastResetDate.isBefore(today)) {
                    usage.setUsedCount(0);
                    usage.setLastReset(today.toString());
                    save(usage);
                }

            } catch (Exception e) {
                // Nếu parse lỗi, reset an toàn cho hôm nay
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
}