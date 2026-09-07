package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionEntity {

    @DocumentId
    private String id;

    @PropertyName("lesson_id")
    private String lessonId;

    @PropertyName("question_text")
    private String questionText;

    // Danh sách đáp án (thường 4 phần tử), hiển thị đúng theo thứ tự này cho học viên
    @PropertyName("options")
    private List<String> options;

    // Vị trí (0-based) của đáp án đúng trong danh sách "options" ở trên.
    // ⚠️ Field này KHÔNG được trả về cho học viên khi làm bài (xem QuizQuestionPublicResponse)
    @PropertyName("correct_option_index")
    private Integer correctOptionIndex;

    @PropertyName("question_order")
    private Integer questionOrder;

    @PropertyName("deleted")
    private Boolean deleted;

    @Exclude
    private LocalDateTime createdAt;

    @Exclude
    private LocalDateTime updatedAt;
}