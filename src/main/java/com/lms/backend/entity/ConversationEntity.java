package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationEntity {

    @DocumentId
    private String id;

    @PropertyName("participants")
    private List<String> participants;

    @Exclude
    private LocalDateTime createdAt;

    @PropertyName("lastMessage")
    private String lastMessage;

    @Exclude
    private LocalDateTime lastMessageTime;
}