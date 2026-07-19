package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RankEntity {

    @DocumentId
    private String id;

    @PropertyName("student_id")
    private String studentId;

    @PropertyName("student_name")
    private String studentName;

    @PropertyName("avatar_url")
    private String avatarUrl;

    @PropertyName("total_xp")
    private Integer totalXp;

    @PropertyName("current_rank")
    private Integer currentRank;

    @PropertyName("trend")
    private String trend;

    @PropertyName("badges")
    private List<String> badges;

    // 🔥 THÊM TRƯỜNG NÀY ĐỂ GHI SỔ CÁC ID ĐÃ NHẬN XP (CHỐNG SPAM)
    @PropertyName("awarded_xp_sources")
    private List<String> awardedXpSources;
}