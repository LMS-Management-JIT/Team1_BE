package com.lms.backend.service;

import com.lms.backend.dto.request.MessageRequest;
import com.lms.backend.dto.response.MessageResponse;

import java.util.List;

public interface IMessageService {

    MessageResponse sendMessage(MessageRequest request);

    List<MessageResponse> getHistory(String conversationId);

    void markAsRead(String conversationId, String receiverId);
}