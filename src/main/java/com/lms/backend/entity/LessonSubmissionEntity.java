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

    // Cloudinary trả về "secure_url" — URL vĩnh viễn (https), có thể lưu thẳng và
    // dùng lại nhiều lần, KHÔNG như signed URL của Firebase Storage (vốn có hạn dùng).
    @PropertyName("secure_url")
    private String secureUrl;

    // Loại tài nguyên THẬT mà Cloudinary tự xác định khi upload (image/video/raw) —
    // bắt buộc phải lưu lại vì API "destroy" (xoá file) không chấp nhận "auto" như lúc upload.
    @PropertyName("resource_type")
    private String resourceType;

    @PropertyName("file_size")
    private Long fileSize;

    @PropertyName("content_type")
    private String contentType;

    @PropertyName("deleted")
    private Boolean deleted;

    @Exclude
    private LocalDateTime submittedAt;
}