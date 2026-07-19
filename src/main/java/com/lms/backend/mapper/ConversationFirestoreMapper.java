package com.lms.backend.mapper;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.entity.ConversationEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConversationFirestoreMapper {

    public Map<String, Object> toMap(ConversationEntity conversation) {

        Map<String, Object> map = new HashMap<>();

        map.put("participants", conversation.getParticipants());
        map.put("lastMessage", conversation.getLastMessage());
        map.put("createdAt", toTimestamp(conversation.getCreatedAt()));
        map.put("lastMessageTime", toTimestamp(conversation.getLastMessageTime()));

        return map;
    }

    @SuppressWarnings("unchecked")
    public ConversationEntity fromDocument(DocumentSnapshot doc) {

        return ConversationEntity.builder()
                .id(doc.getId())
                .participants((List<String>) doc.get("participants"))
                .lastMessage(doc.getString("lastMessage"))
                .createdAt(toLocalDateTime(doc.getTimestamp("createdAt")))
                .lastMessageTime(toLocalDateTime(doc.getTimestamp("lastMessageTime")))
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