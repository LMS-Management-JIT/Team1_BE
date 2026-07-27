package com.lms.backend.service;

import com.lms.backend.dto.request.NotificationCreateRequest;
import com.lms.backend.dto.response.NotificationResponse;

import java.util.List;
import java.util.Map;

public interface INotificationService {

    // Gọi nội bộ từ các service khác (RankRepository, LessonSubmissionServiceImpl...)
    // khi có sự kiện nghiệp vụ cần báo cho học viên.
    NotificationResponse create(NotificationCreateRequest request);

    List<NotificationResponse> getByStudentId(String studentId, int limit);

    long countUnread(String studentId);

    void markAsRead(String id);

    void markAllAsRead(String studentId);

    List<Map<String, Object>> getMyNotifications(String accountId);

    void markAllAsReadByAccount(String accountId);

    void markAsRead(String accountId, String type, String notificationDocId);
}
