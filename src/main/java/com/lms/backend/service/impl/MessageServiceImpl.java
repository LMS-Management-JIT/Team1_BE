package com.lms.backend.service.impl;

import com.lms.backend.dto.request.MessageRequest;
import com.lms.backend.dto.response.MessageResponse;
import com.lms.backend.entity.ConversationEntity;
import com.lms.backend.entity.MessageEntity;
import com.lms.backend.mapper.MessageMapper;
import com.lms.backend.repository.ConversationRepository;
import com.lms.backend.repository.MessageRepository;
import com.lms.backend.service.IMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements IMessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final MessageMapper messageMapper;

    @Override
    public MessageResponse sendMessage(MessageRequest request) {

        ConversationEntity conversation = conversationRepository
                .findById(request.getConversationId());

        if (conversation == null) {
            throw new NoSuchElementException("Conversation not found");
        }

        MessageEntity message = messageMapper.toEntity(request);
        MessageEntity saved = messageRepository.save(message);

        conversation.setLastMessage(request.getContent());
        conversation.setLastMessageTime(LocalDateTime.now());
        conversationRepository.save(conversation);

        return messageMapper.toResponse(saved);
    }

    @Override
    public List<MessageResponse> getHistory(String conversationId) {

        ConversationEntity conversation = conversationRepository.findById(conversationId);

        if (conversation == null) {
            throw new NoSuchElementException("Conversation not found");
        }

        return messageRepository.findByConversationId(conversationId)
                .stream()
                .map(messageMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(String conversationId, String receiverId) {

        messageRepository.markAsRead(conversationId, receiverId);
    }
}