package com.lms.backend.mapper;

import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.entity.RankEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RankMapper {

    @SuppressWarnings("unchecked")
    public RankEntity fromDocument(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) {
            return null;
        }

        List<String> badgesList = new ArrayList<>();
        Object badgesObj = doc.get("badges");
        if (badgesObj instanceof List) {
            badgesList = (List<String>) badgesObj;
        }

        // Đọc trường awarded_xp_sources
        List<String> awardedSources = new ArrayList<>();
        Object sourcesObj = doc.get("awarded_xp_sources");
        if (sourcesObj instanceof List) {
            awardedSources = (List<String>) sourcesObj;
        }

        String studentId = doc.getString("student_id") != null ? doc.getString("student_id") : doc.getString("studentId");
        String studentName = doc.getString("student_name") != null ? doc.getString("student_name") : doc.getString("studentName");
        String avatarUrl = doc.getString("avatar_url") != null ? doc.getString("avatar_url") : doc.getString("avatarUrl");
        Long totalXpLong = doc.getLong("total_xp") != null ? doc.getLong("total_xp") : doc.getLong("totalXp");
        Long currentRankLong = doc.getLong("current_rank") != null ? doc.getLong("current_rank") : doc.getLong("currentRank");

        return RankEntity.builder()
                .id(doc.getId())
                .studentId(studentId)
                .studentName(studentName)
                .avatarUrl(avatarUrl)
                .totalXp(totalXpLong != null ? totalXpLong.intValue() : 0)
                .currentRank(currentRankLong != null ? currentRankLong.intValue() : 999)
                .trend(doc.getString("trend"))
                .badges(badgesList)
                .awardedXpSources(awardedSources) // Gắn vào entity
                .build();
    }
}