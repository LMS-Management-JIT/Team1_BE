package com.lms.backend.service.impl;

import com.lms.backend.dto.request.NotificationCreateRequest;
import com.lms.backend.dto.response.NotificationResponse;
import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.mapper.NotificationMapper;
import com.lms.backend.repository.NotificationRepository;
import com.lms.backend.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    // --- LUỒNG THEO ACCOUNT (USER INBOX - MULTI SUB-COLLECTIONS) ---

    @Override
    public List<Map<String, Object>> getMyNotifications(String accountId) {
        try {
            return notificationRepository.getMyInbox(accountId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy thông báo: " + e.getMessage(), e);
        }
    }

    @Override
    public void markAsRead(String accountId, String type, String notificationDocId) {
        try {
            notificationRepository.markAsRead(accountId, type, notificationDocId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu đã đọc: " + e.getMessage(), e);
        }
    }

    @Override
    public void markAllAsReadByAccount(String accountId) {
        try {
            notificationRepository.markAllAsReadByAccount(accountId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu tất cả đã đọc theo account: " + e.getMessage(), e);
        }
    }

    // --- LUỒNG THEO STUDENT (LEGACY / SINGLE COLLECTION) ---

    @Override
    public NotificationResponse create(NotificationCreateRequest request) {
        if (request == null || request.getStudentId() == null || request.getStudentId().isBlank()) {
            // Không chặn luồng nghiệp vụ chính chỉ vì thiếu studentId
            return null;
        }

        NotificationEntity entity = notificationMapper.toEntity(request);
        NotificationEntity saved = notificationRepository.save(entity);
        return notificationMapper.toResponse(saved);
    }

    @Override
    public List<NotificationResponse> getByStudentId(String studentId, int limit) {
        return notificationRepository.findByStudentId(studentId, limit)
                .stream()
                .map(notificationMapper::toResponse)
                .toList(); // JDK 16+ / JDK 21
    }

    @Override
    public long countUnread(String studentId) {
        return notificationRepository.countUnread(studentId);
    }

    @Override
    public void markAsRead(String id) {
        try {
            notificationRepository.markAsRead(id);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu đã đọc: " + e.getMessage(), e);
        }
    }

    @Override
    public void markAllAsRead(String studentId) {
        try {
            notificationRepository.markAllAsRead(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đánh dấu tất cả đã đọc: " + e.getMessage(), e);
        }
    }
}