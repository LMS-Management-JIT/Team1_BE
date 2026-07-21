package com.lms.backend.service.impl;

import com.lms.backend.dto.request.ConversationRequest;
import com.lms.backend.dto.response.ConversationResponse;
import com.lms.backend.entity.AccountEntity;
import com.lms.backend.entity.ConversationEntity;
import com.lms.backend.entity.ProfileEntity;
import com.lms.backend.entity.RoleEntity;
import com.lms.backend.mapper.ConversationMapper;
import com.lms.backend.repository.AccountRepository;
import com.lms.backend.repository.ConversationRepository;
import com.lms.backend.repository.ProfileRepository;
import com.lms.backend.repository.RoleRepository;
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
    private final AccountRepository accountRepository;
    private final ProfileRepository profileRepository;
    private final RoleRepository roleRepository;

    @Override
    public ConversationResponse getOrCreateConversation(ConversationRequest request) {

        ConversationEntity existing = conversationRepository
                .findByTwoParticipants(request.getSenderId(), request.getReceiverId());

        if (existing != null) {
            return enrich(conversationMapper.toResponse(existing), request.getSenderId());
        }

        ConversationEntity newConversation = ConversationEntity.builder()
                .participants(List.of(request.getSenderId(), request.getReceiverId()))
                .createdAt(LocalDateTime.now())
                .build();

        ConversationEntity saved = conversationRepository.save(newConversation);

        return enrich(conversationMapper.toResponse(saved), request.getSenderId());
    }

    @Override
    public List<ConversationResponse> getConversationsOfUser(String accountId) {

        return conversationRepository.findByParticipant(accountId)
                .stream()
                .sorted(Comparator.comparing(
                        ConversationEntity::getLastMessageTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(conversationMapper::toResponse)
                .map(response -> enrich(response, accountId))
                .collect(Collectors.toList());
    }

    // Tìm ra người còn lại trong conversation (không phải currentAccountId),
    // rồi lấy tên + role của họ để FE hiển thị avatar/tên và chia tab Giáo viên/Học sinh
    private ConversationResponse enrich(ConversationResponse response, String currentAccountId) {

        if (response == null || response.getParticipants() == null) {
            return response;
        }

        String otherId = response.getParticipants().stream()
                .filter(id -> !id.equals(currentAccountId))
                .findFirst()
                .orElse(null);

        if (otherId == null) {
            return response;
        }

        try {
            AccountEntity account = accountRepository.findEntityById(otherId);
            ProfileEntity profile = profileRepository.findByAccountId(otherId);

            String roleName = null;
            if (account != null && account.getRoleId() != null) {
                RoleEntity role = roleRepository.findById(account.getRoleId()).orElse(null);
                roleName = role != null ? role.getName() : null;
            }

            response.setOtherAccountId(otherId);
            response.setOtherFullName(profile != null ? profile.getFullName() : null);
            response.setOtherRole(roleName);

        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }

        return response;
    }
}