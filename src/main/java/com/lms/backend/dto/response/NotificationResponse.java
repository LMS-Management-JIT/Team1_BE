package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String id;
    private String studentId;
    private String type;
    private String title;
    private String message;
    private String refId;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
