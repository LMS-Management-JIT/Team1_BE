package com.lms.backend.service;

import com.lms.backend.dto.request.QuizQuestionRequest;
import com.lms.backend.dto.request.QuizSubmissionRequest;
import com.lms.backend.dto.response.QuizQuestionPublicResponse;
import com.lms.backend.dto.response.QuizQuestionResponse;
import com.lms.backend.dto.response.QuizSubmissionResponse;

import java.util.List;

public interface IQuizQuestionService {

    QuizQuestionResponse create(QuizQuestionRequest request);

    QuizQuestionResponse update(String id, QuizQuestionRequest request);

    void delete(String id);

    // Danh sách CÓ đáp án đúng — dùng để giảng viên tự kiểm tra lại qua Postman, KHÔNG dùng cho học viên
    List<QuizQuestionResponse> getFullByLessonId(String lessonId);

    // Danh sách KHÔNG có đáp án đúng — dùng khi học viên làm bài
    List<QuizQuestionPublicResponse> getPublicByLessonId(String lessonId);

    QuizSubmissionResponse submit(QuizSubmissionRequest request);
}
