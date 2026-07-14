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
}