package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.RankEntity;
import com.lms.backend.mapper.RankMapper; // Import Mapper mới
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor // Thêm Lombok để tự động inject Mapper
public class RankRepository {

    private static final String COLLECTION_NAME = "ranks";
    private final RankMapper rankMapper; // Khai báo Mapper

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
    // HÀM CỘNG ĐIỂM XP CHO HỌC VIÊN
    // 🏆 NÂNG CẤP HÀM: THÊM THAM SỐ sourceId ĐỂ GHI SỔ CHỐNG HACK
    // (Giữ nguyên các hàm phía trên của RankRepository)

    // 🏆 HÀM CỘNG ĐIỂM CHỐNG HACK (SỬ DỤNG TRƯỜNG GHI SỔ ẨN)
    public void addXp(String studentId, int xpToAdd, String sourceId) throws Exception {
        var query = firestore().collection(COLLECTION_NAME)
                .whereEqualTo("student_id", studentId).get();

        var documents = query.get().getDocuments();

        if (!documents.isEmpty()) {
            var doc = documents.get(0);

            // 1. Lấy sổ ghi chép (awarded_xp_sources) ra kiểm tra
            Object sourcesObj = doc.get("awarded_xp_sources");
            List<String> awardedSources = new java.util.ArrayList<>();
            if (sourcesObj instanceof List) {
                awardedSources.addAll((List<String>) sourcesObj);
            }

            // 2. Chống Hack: Nếu ID bài học/Topic đã nhận XP rồi -> Khóa ngay!
            if (sourceId != null && !sourceId.trim().isEmpty()) {
                if (awardedSources.contains(sourceId)) {
                    System.out.println("⚠️ [CHỐNG HACK] Sinh viên " + studentId + " định gian lận cày XP từ nguồn: " + sourceId);
                    return; // Thoát ngay, KHÔNG CỘNG XP!
                }
                awardedSources.add(sourceId); // Chưa có thì ghi vào sổ
            }

            // 3. Tiến hành cộng điểm
            Long currentXp = doc.getLong("total_xp");
            if (currentXp == null) currentXp = 0L;

            java.util.Map<String, Object> updates = new java.util.HashMap<>();
            updates.put("total_xp", currentXp + xpToAdd);
            updates.put("awarded_xp_sources", awardedSources); // Lưu lại sổ mới

            doc.getReference().update(updates).get();
        } else {
            // NẾU LÀ TÀI KHOẢN MỚI HOÀN TOÀN
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("student_id", studentId);
            map.put("student_name", "Học viên demo");
            map.put("avatar_url", "https://api.dicebear.com/7.x/avataaars/svg?seed=" + studentId);
            map.put("total_xp", xpToAdd);
            map.put("current_rank", 999);
            map.put("trend", "NEW");
            map.put("badges", new java.util.ArrayList<>()); // Badges để trống nguyên bản

            List<String> awardedSources = new java.util.ArrayList<>();
            if (sourceId != null && !sourceId.trim().isEmpty()) {
                awardedSources.add(sourceId);
            }
            map.put("awarded_xp_sources", awardedSources); // Tạo sổ ẩn

            firestore().collection(COLLECTION_NAME).add(map).get();
        }
    }
}
