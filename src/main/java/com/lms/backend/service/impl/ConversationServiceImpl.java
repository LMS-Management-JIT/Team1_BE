package com.lms.backend.service.impl;

import com.lms.backend.dto.request.ConversationRequest;
import com.lms.backend.dto.response.ConversationResponse;
import com.lms.backend.entity.ConversationEntity;
import com.lms.backend.mapper.ConversationMapper;
import com.lms.backend.repository.ConversationRepository;
import com.lms.backend.service.IConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements IConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationMapper conversationMapper;

    @Override
    public ConversationResponse getOrCreateConversation(ConversationRequest request) {

        ConversationEntity existing = conversationRepository
                .findByTwoParticipants(request.getSenderId(), request.getReceiverId());

        if (existing != null) {
            return conversationMapper.toResponse(existing);
        }

        ConversationEntity newConversation = ConversationEntity.builder()
                .participants(List.of(request.getSenderId(), request.getReceiverId()))
                .createdAt(LocalDateTime.now())
                .build();

        ConversationEntity saved = conversationRepository.save(newConversation);

        return conversationMapper.toResponse(saved);
    }

    @Override
    public List<ConversationResponse> getConversationsOfUser(String accountId) {

        return conversationRepository.findByParticipant(accountId)
                .stream()
                .sorted(Comparator.comparing(
                        ConversationEntity::getLastMessageTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(conversationMapper::toResponse)
                .collect(Collectors.toList());
    }
}