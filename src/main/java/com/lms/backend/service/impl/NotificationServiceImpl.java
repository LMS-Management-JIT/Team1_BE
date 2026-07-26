package com.lms.backend.service.impl;

import com.lms.backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl {

    private final NotificationRepository notificationRepository;

    public List<Map<String, Object>> getMyNotifications(String accountId) {
        try {
            return notificationRepository.getMyInbox(accountId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy thông báo: " + e.getMessage());
        }
    }

    // BỔ SUNG
    public void markAsRead(String accountId, String type, String notificationDocId) {
        try {
            notificationRepository.markAsRead(accountId, type, notificationDocId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu đã đọc: " + e.getMessage());
        }
    }

    // BỔ SUNG
    public void markAllAsRead(String accountId) {
        try {
            notificationRepository.markAllAsRead(accountId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu tất cả đã đọc: " + e.getMessage());
        }
    }
}