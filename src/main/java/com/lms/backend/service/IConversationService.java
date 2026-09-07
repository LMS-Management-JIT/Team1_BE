package com.lms.backend.service;

import com.lms.backend.dto.request.ConversationRequest;
import com.lms.backend.dto.response.ConversationResponse;

import java.util.List;

public interface IConversationService {

    ConversationResponse getOrCreateConversation(ConversationRequest request);

    List<ConversationResponse> getConversationsOfUser(String accountId);

    // Danh sách TẤT CẢ giáo viên/học sinh có thể nhắn tin (không chỉ những người đã có hội thoại)
    // Người đã từng nhắn thì có kèm lastMessage, người chưa từng nhắn thì id = null
    List<ConversationResponse> getContactsOfUser(String accountId);
}