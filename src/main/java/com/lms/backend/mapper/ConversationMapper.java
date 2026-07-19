package com.lms.backend.mapper;

import com.lms.backend.dto.response.ConversationResponse;
import com.lms.backend.entity.ConversationEntity;
import org.springframework.stereotype.Component;

@Component
public class ConversationMapper {

    public ConversationResponse toResponse(ConversationEntity conversation) {

        if (conversation == null) {
            return null;
        }

        return ConversationResponse.builder()
                .id(conversation.getId())
                .participants(conversation.getParticipants())
                .lastMessage(conversation.getLastMessage())
                .lastMessageTime(conversation.getLastMessageTime())
                .createdAt(conversation.getCreatedAt())
                .build();
    }
}