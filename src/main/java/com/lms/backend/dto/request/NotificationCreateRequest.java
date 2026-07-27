package com.lms.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO nội bộ — các service khác (RankRepository, LessonSubmissionServiceImpl...)
 * dùng để yêu cầu tạo thông báo mới. KHÔNG expose trực tiếp qua REST endpoint,
 * vì việc tạo thông báo luôn phải đi kèm một hành động nghiệp vụ thật
 * (cộng XP, chấm bài, thêm vào lớp...), không phải thứ client tự ý gọi.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationCreateRequest {

    private String studentId;
    private String type;
    private String title;
    private String message;
    private String refId;
}
