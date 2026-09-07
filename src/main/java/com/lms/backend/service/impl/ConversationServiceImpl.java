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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    @Override
    public List<ConversationResponse> getContactsOfUser(String accountId) {

        try {
            // 1. Lấy toàn bộ hội thoại hiện có của user, index theo otherAccountId để merge nhanh
            List<ConversationEntity> existingConversations = conversationRepository.findByParticipant(accountId);

            Map<String, ConversationEntity> conversationByOtherId = new HashMap<>();
            for (ConversationEntity conversation : existingConversations) {

                if (conversation.getParticipants() == null) {
                    continue;
                }

                String otherId = conversation.getParticipants().stream()
                        .filter(id -> !id.equals(accountId))
                        .findFirst()
                        .orElse(null);

                if (otherId != null) {
                    conversationByOtherId.put(otherId, conversation);
                }
            }

            // 2. Preload roles + profiles 1 lần để tránh gọi Firestore N lần khi duyệt toàn bộ account
            Map<String, String> roleNameById = roleRepository.findAllActive().stream()
                    .collect(Collectors.toMap(RoleEntity::getId, r -> r.getName() == null ? "" : r.getName(), (a, b) -> a));

            Map<String, ProfileEntity> profileByAccountId = profileRepository.findAllActive().stream()
                    .filter(p -> p.getAccountId() != null)
                    .collect(Collectors.toMap(ProfileEntity::getAccountId, p -> p, (a, b) -> a));

            // 3. Duyệt toàn bộ account đang active (trừ chính mình), chỉ giữ lại GIÁO VIÊN / HỌC SINH
            List<ConversationResponse> result = new ArrayList<>();

            for (AccountEntity account : accountRepository.findAllActiveEntities()) {

                if (account.getId() == null || account.getId().equals(accountId)) {
                    continue;
                }

                String roleName = account.getRoleId() != null ? roleNameById.get(account.getRoleId()) : null;

                if (!"TEACHER".equals(roleName) && !"STUDENT".equals(roleName)) {
                    continue;
                }

                ProfileEntity profile = profileByAccountId.get(account.getId());
                String fullName = profile != null ? profile.getFullName() : null;

                ConversationEntity existing = conversationByOtherId.get(account.getId());

                if (existing != null) {
                    // Đã từng nhắn tin -> trả về kèm lịch sử tin nhắn gần nhất
                    ConversationResponse response = conversationMapper.toResponse(existing);
                    response.setOtherAccountId(account.getId());
                    response.setOtherFullName(fullName);
                    response.setOtherRole(roleName);
                    result.add(response);
                } else {
                    // Chưa từng nhắn tin -> trả về "liên hệ ảo", id = null để FE hiểu là chưa có conversation
                    result.add(ConversationResponse.builder()
                            .id(null)
                            .participants(null)
                            .lastMessage(null)
                            .lastMessageTime(null)
                            .createdAt(null)
                            .otherAccountId(account.getId())
                            .otherFullName(fullName)
                            .otherRole(roleName)
                            .build());
                }
            }

            // 4. Sắp xếp: người đã nhắn tin lên trước (mới nhất trước), người chưa nhắn thì xếp theo tên A-Z
            result.sort((a, b) -> {

                boolean aHasChat = a.getLastMessageTime() != null;
                boolean bHasChat = b.getLastMessageTime() != null;

                if (aHasChat && bHasChat) {
                    return b.getLastMessageTime().compareTo(a.getLastMessageTime());
                }
                if (aHasChat) {
                    return -1;
                }
                if (bHasChat) {
                    return 1;
                }

                String nameA = a.getOtherFullName() != null ? a.getOtherFullName() : "";
                String nameB = b.getOtherFullName() != null ? b.getOtherFullName() : "";
                return nameA.compareToIgnoreCase(nameB);
            });

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Không thể tải danh sách liên hệ chat", e);
        }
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