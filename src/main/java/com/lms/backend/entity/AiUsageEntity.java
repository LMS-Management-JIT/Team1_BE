package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiUsageEntity {

    @DocumentId
    private String id;

    @PropertyName("userId")
    private String userId;

    @PropertyName("topicId")
    private String topicId;

    @PropertyName("usedCount")
    private int usedCount;

    @PropertyName("limit")
    private int limit;

    @PropertyName("lastReset")
    private String lastReset;
}