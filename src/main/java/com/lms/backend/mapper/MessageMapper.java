package com.lms.backend.mapper;

import com.lms.backend.dto.request.MessageRequest;
import com.lms.backend.dto.response.MessageResponse;
import com.lms.backend.entity.MessageEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MessageMapper {

    public MessageEntity toEntity(MessageRequest request) {

        if (request == null) {
            return null;
        }

        return MessageEntity.builder()
                .conversationId(request.getConversationId())
                .senderId(request.getSenderId())
                .receiverId(request.getReceiverId())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .status("SENT")
                .build();
    }

    public MessageResponse toResponse(MessageEntity message) {

        if (message == null) {
            return null;
        }

        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .receiverId(message.getReceiverId())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .status(message.getStatus())
                .build();
    }
}