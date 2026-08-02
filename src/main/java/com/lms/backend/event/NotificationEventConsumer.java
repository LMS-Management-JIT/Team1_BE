package com.lms.backend.event;

import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationEventConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "notification-events", groupId = "lms-notification-service")
    public void consume(NotificationEvent event) {
        try {
            NotificationEntity notification = NotificationEntity.builder()
                    .studentId(event.getStudentId())
                    .type(event.getType())
                    .title(event.getTitle())
                    .message(event.getMessage())
                    .refId(event.getRefId())
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Không thể xử lý NotificationEvent cho studentId={}: {}",
                    event.getStudentId(), e.getMessage());
        }
    }
}
