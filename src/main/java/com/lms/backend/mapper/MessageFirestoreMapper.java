package com.lms.backend.mapper;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.entity.MessageEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class MessageFirestoreMapper {

    public Map<String, Object> toMap(MessageEntity message) {

        Map<String, Object> map = new HashMap<>();

        map.put("conversationId", message.getConversationId());
        map.put("senderId", message.getSenderId());
        map.put("receiverId", message.getReceiverId());
        map.put("content", message.getContent());
        map.put("createdAt", toTimestamp(message.getCreatedAt()));
        map.put("status", message.getStatus());

        return map;
    }

    public MessageEntity fromDocument(DocumentSnapshot doc) {

        return MessageEntity.builder()
                .id(doc.getId())
                .conversationId(doc.getString("conversationId"))
                .senderId(doc.getString("senderId"))
                .receiverId(doc.getString("receiverId"))
                .content(doc.getString("content"))
                .createdAt(toLocalDateTime(doc.getTimestamp("createdAt")))
                .status(doc.getString("status"))
                .build();
    }

    private Timestamp toTimestamp(LocalDateTime time) {

        if (time == null) {
            return null;
        }

        return Timestamp.of(
                Date.from(time.atZone(ZoneId.systemDefault()).toInstant())
        );
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {

        if (timestamp == null) {
            return null;
        }

        return timestamp.toDate()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
}