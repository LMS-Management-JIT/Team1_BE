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
public class LessonSubmissionResponse {

    private String id;
    private String studentId;
    private String lessonId;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String downloadUrl; // signed URL tạo mới mỗi lần trả response, còn hạn 1 giờ
    private LocalDateTime submittedAt;
}
