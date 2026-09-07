package com.lms.backend.controller;

import com.lms.backend.dto.request.MessageRequest;
import com.lms.backend.dto.response.MessageResponse;
import com.lms.backend.service.IMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatSocketController {

    private final IMessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    // Client gửi lên: destination = /app/chat.send
    @MessageMapping("/chat.send")
    public void sendMessage(MessageRequest request) {

        // Tái sử dụng lại đúng service đã build ở Phase 4
        // => vẫn lưu Firestore y hệt REST, chỉ khác cổng vào
        MessageResponse response = messageService.sendMessage(request);

        // Đẩy tin nhắn realtime cho tất cả client đang subscribe conversation này
        messagingTemplate.convertAndSend(
                "/topic/chat/" + response.getConversationId(),
                response
        );

        // 🔔 Đẩy thêm 1 sự kiện "có tin nhắn mới" riêng cho người nhận (theo accountId),
        // dùng để hiện toast/badge kể cả khi họ KHÔNG đang mở đúng cuộc trò chuyện này
        // hoặc đang đóng hẳn khung chat. Không phụ thuộc Principal của Spring
        // (vì Principal đang là email, còn client subscribe theo accountId) nên
        // dùng luôn topic công khai riêng theo accountId cho đơn giản, an toàn.
        messagingTemplate.convertAndSend(
                "/topic/chat-notify/" + response.getReceiverId(),
                response
        );
    }
}