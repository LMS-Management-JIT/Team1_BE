package com.lms.backend.service.impl;

import com.lms.backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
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
}