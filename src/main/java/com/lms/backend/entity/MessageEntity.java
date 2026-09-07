package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageEntity {

    @DocumentId
    private String id;

    @PropertyName("conversationId")
    private String conversationId;

    @PropertyName("senderId")
    private String senderId;

    @PropertyName("receiverId")
    private String receiverId;

    @PropertyName("content")
    private String content;

    @Exclude
    private LocalDateTime createdAt;

    @PropertyName("status")
    private String status;
}