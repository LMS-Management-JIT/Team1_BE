package com.lms.backend.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserActivityProducer {

    // Khai báo đúng kiểu dữ liệu khớp với Bean vừa tạo
    private final KafkaTemplate<String, UserActivityEvent> kafkaTemplate;

    public void publishActivity(UserActivityEvent event) {
        kafkaTemplate.send("user-activity-events", event.getStudentId(), event);
    }
}