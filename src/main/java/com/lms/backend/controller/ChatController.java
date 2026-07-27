package com.lms.backend.controller;

import com.lms.backend.dto.request.ConversationRequest;
import com.lms.backend.dto.request.MessageRequest;
import com.lms.backend.dto.response.ConversationResponse;
import com.lms.backend.dto.response.MessageResponse;
import com.lms.backend.service.IConversationService;
import com.lms.backend.service.IMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

    private final IConversationService conversationService;
    private final IMessageService messageService;

    // Tạo conversation mới, hoặc trả về conversation đã có giữa 2 người
    @PostMapping("/conversations")
    public ResponseEntity<ConversationResponse> createConversation(
            @Valid @RequestBody ConversationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conversationService.getOrCreateConversation(request));
    }

    // Danh sách hội thoại của 1 user (hiển thị sidebar)
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getConversations(
            @RequestParam String accountId) {

        return ResponseEntity.ok(
                conversationService.getConversationsOfUser(accountId)
        );
    }

    // Danh sách TẤT CẢ giáo viên/học sinh có thể nhắn tin (kể cả chưa từng chat)
    // Dùng cho khung "Tin nhắn" ở FE: ai chưa chat thì FE tự hiện "Hãy bắt đầu cuộc trò chuyện"
    @GetMapping("/contacts")
    public ResponseEntity<List<ConversationResponse>> getContacts(
            @RequestParam String accountId) {

        return ResponseEntity.ok(
                conversationService.getContactsOfUser(accountId)
        );
    }

    // Lấy lịch sử tin nhắn trong 1 conversation
    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @PathVariable String conversationId) {

        return ResponseEntity.ok(
                messageService.getHistory(conversationId)
        );
    }

    // Gửi tin nhắn (REST — bước sau sẽ có thêm bản Socket)
    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @Valid @RequestBody MessageRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessage(request));
    }

    // Đánh dấu đã đọc toàn bộ tin nhắn trong conversation
    @PutMapping("/conversations/{conversationId}/read")
    public ResponseEntity<String> markAsRead(
            @PathVariable String conversationId,
            @RequestParam String receiverId) {

        messageService.markAsRead(conversationId, receiverId);
        return ResponseEntity.ok("Marked as read.");
    }
}