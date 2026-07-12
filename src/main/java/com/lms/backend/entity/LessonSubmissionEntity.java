package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonSubmissionEntity {

    @DocumentId
    private String id;

    @PropertyName("student_id")
    private String studentId;

    @PropertyName("lesson_id")
    private String lessonId;

    @PropertyName("file_name")
    private String fileName;

    // Cloudinary trả về "public_id" (mã định danh nội bộ, dùng nếu cần xoá file sau này)
    @PropertyName("public_id")
    private String publicId;
    
    @PropertyName("secure_url")
    private String secureUrl;

    @PropertyName("file_size")
    private Long fileSize;

    @PropertyName("content_type")
    private String contentType;

    @PropertyName("deleted")
    private Boolean deleted;

    @Exclude
    private LocalDateTime submittedAt;
}
