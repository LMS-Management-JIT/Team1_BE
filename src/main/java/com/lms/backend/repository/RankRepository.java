package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.NotificationEntity;       
import com.lms.backend.entity.NotificationType;          
import com.lms.backend.entity.ProfileEntity;              
import com.lms.backend.entity.RankEntity;
import com.lms.backend.entity.StudentEntity;              
import com.lms.backend.mapper.NotificationMapper;         
import com.lms.backend.mapper.RankMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;                           
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class RankRepository {

    private static final String COLLECTION_NAME = "ranks";
    private static final String NOTIFICATION_COLLECTION = "notifications";  
    private final RankMapper rankMapper;
    private final NotificationMapper notificationMapper;
    private final StudentRepository studentRepository;
    private final ProfileRepository profileRepository;
    private final LessonRepository lessonRepository;

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    public String saveRank(RankEntity rankEntity) throws ExecutionException, InterruptedException {
        DocumentReference ref = firestore().collection(COLLECTION_NAME).document();
        rankEntity.setId(ref.getId());

        // Tạo một Map để set cho đúng chuẩn snake_case dưới DB
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("student_id", rankEntity.getStudentId());
        map.put("student_name", rankEntity.getStudentName());
        map.put("avatar_url", rankEntity.getAvatarUrl());
        map.put("total_xp", rankEntity.getTotalXp());
        map.put("current_rank", rankEntity.getCurrentRank());
        map.put("trend", rankEntity.getTrend());
        map.put("badges", rankEntity.getBadges());

        ref.set(map).get();
        return ref.getId();
    }

    public List<RankEntity> getLeaderboard() throws ExecutionException, InterruptedException {
        List<RankEntity> list = new ArrayList<>();

        // 1. Không dùng orderBy của Firestore nữa để tránh lỗi rỗng do sai tên field hoặc thiếu Index
        ApiFuture<QuerySnapshot> future = firestore()
                .collection(COLLECTION_NAME)
                .get();

        for (DocumentSnapshot doc : future.get().getDocuments()) {
            RankEntity entity = rankMapper.fromDocument(doc);
            if (entity != null) {
                list.add(entity);
            }
        }

        // 2. Tự động sắp xếp bằng Java theo currentRank (Từ bé đến lớn 1, 2, 3...)
        list.sort((r1, r2) -> {
            int rank1 = r1.getCurrentRank() != null ? r1.getCurrentRank() : 999;
            int rank2 = r2.getCurrentRank() != null ? r2.getCurrentRank() : 999;
            return Integer.compare(rank1, rank2);
        });

        return list;
    }

    public void addXp(String studentId, int xpToAdd, String sourceId) throws Exception {
        var query = firestore().collection(COLLECTION_NAME)
                .whereEqualTo("student_id", studentId).get();

        var documents = query.get().getDocuments();

        if (!documents.isEmpty()) {
            var doc = documents.get(0);

            Object sourcesObj = doc.get("awarded_xp_sources");
            List<String> awardedSources = new java.util.ArrayList<>();
            if (sourcesObj instanceof List) {
                awardedSources.addAll((List<String>) sourcesObj);
            }

            if (sourceId != null && !sourceId.trim().isEmpty()) {
                if (awardedSources.contains(sourceId)) {
                    System.out.println("⚠️ [CHỐNG HACK] Sinh viên " + studentId + " định gian lận cày XP từ nguồn: " + sourceId);
                    return;
                }
                awardedSources.add(sourceId);
            }

            Long currentXp = doc.getLong("total_xp");
            if (currentXp == null) currentXp = 0L;
            long newXp = currentXp + xpToAdd;

            java.util.Map<String, Object> updates = new java.util.HashMap<>();
            updates.put("total_xp", newXp);
            updates.put("awarded_xp_sources", awardedSources);
            updates.put("student_name", resolveStudentName(studentId));

            doc.getReference().update(updates).get();

            if (!isRealLesson(sourceId)) {
                notifyXpEarned(studentId, xpToAdd, newXp);
            }

        } else {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("student_id", studentId);
            map.put("student_name", resolveStudentName(studentId));
            map.put("avatar_url", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + studentId);
            map.put("total_xp", xpToAdd);
            map.put("current_rank", 999);
            map.put("trend", "NEW");
            map.put("badges", new java.util.ArrayList<>());

            List<String> awardedSources = new java.util.ArrayList<>();
            if (sourceId != null && !sourceId.trim().isEmpty()) {
                awardedSources.add(sourceId);
            }
            map.put("awarded_xp_sources", awardedSources);

            firestore().collection(COLLECTION_NAME).add(map).get();

            if (!isRealLesson(sourceId)) {
                notifyXpEarned(studentId, xpToAdd, xpToAdd);
            }
        }
    }

    public int migrateLegacyStudentNames() throws Exception {
        var documents = firestore().collection(COLLECTION_NAME).get().get().getDocuments();

        int fixedCount = 0;

        for (var doc : documents) {
            String currentName = doc.getString("student_name");
            String studentId = doc.getString("student_id");

            if (!"Học viên demo".equals(currentName) || studentId == null) {
                continue;
            }

            String realName = resolveStudentName(studentId);

            if (!"Học viên mới".equals(realName)) {
                doc.getReference().update("student_name", realName).get();
                fixedCount++;
            }
        }

        return fixedCount;
    }

    private String resolveStudentName(String studentId) {
        try {
            StudentEntity student = studentRepository.findById(studentId);
            if (student == null || student.getProfileId() == null) {
                return "Học viên mới";
            }

            ProfileEntity profile = profileRepository.findById(student.getProfileId());
            if (profile == null || profile.getFullName() == null || profile.getFullName().isBlank()) {
                return "Học viên mới";
            }

            return profile.getFullName();

        } catch (Exception e) {
            System.err.println("Không thể tra tên học viên " + studentId + " cho bảng xếp hạng: " + e.getMessage());
            return "Học viên mới";
        }
    }

    private boolean isRealLesson(String sourceId) {
        if (sourceId == null || sourceId.isBlank()) {
            return false;
        }
        try {
            return lessonRepository.findById(sourceId) != null;
        } catch (Exception e) {
            return false;
        }
    }

    private void notifyXpEarned(String studentId, int xpEarned, long totalXp) {
        try {
            NotificationEntity notification = NotificationEntity.builder()
                    .studentId(studentId)
                    .type(NotificationType.XP_EARNED)
                    .title("Bạn vừa nhận được +" + xpEarned + " XP!")
                    .message("Tổng điểm hiện tại: " + totalXp + " XP.")
                    .refId(null)
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            firestore().collection(NOTIFICATION_COLLECTION)
                    .document()
                    .set(notificationMapper.toFirestoreMap(notification))
                    .get();

        } catch (Exception e) {
            // Không throw ra ngoài — mất thông báo không nghiêm trọng bằng mất điểm XP đã cộng
            System.err.println("Không thể tạo thông báo XP_EARNED cho " + studentId + ": " + e.getMessage());
        }
    }
}
