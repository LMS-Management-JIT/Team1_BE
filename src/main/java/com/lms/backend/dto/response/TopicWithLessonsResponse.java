package com.lms.backend.dto.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TopicWithLessonsResponse {
    private String id;
    private String topicName;
    private List<LessonResponse> lessons; // Danh sách bài học xổ ra khi click vào Topic
}