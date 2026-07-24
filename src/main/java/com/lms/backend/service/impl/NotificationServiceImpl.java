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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public NotificationResponse create(NotificationCreateRequest request) {

        if (request == null || request.getStudentId() == null || request.getStudentId().isBlank()) {
            // Không chặn luồng nghiệp vụ chính (cộng XP, chấm bài...) chỉ vì thiếu studentId để gửi thông báo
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
                .collect(Collectors.toList());
    }

    @Override
    public long countUnread(String studentId) {
        return notificationRepository.countUnread(studentId);
    }

    @Override
    public void markAsRead(String id) {
        notificationRepository.markAsRead(id);
    }

    @Override
    public void markAllAsRead(String studentId) {
        notificationRepository.markAllAsRead(studentId);
    }
}
