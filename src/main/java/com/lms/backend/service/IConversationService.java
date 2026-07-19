package com.lms.backend.service;

import com.lms.backend.dto.request.ConversationRequest;
import com.lms.backend.dto.response.ConversationResponse;

import java.util.List;

public interface IConversationService {

    ConversationResponse getOrCreateConversation(ConversationRequest request);

    List<ConversationResponse> getConversationsOfUser(String accountId);
}