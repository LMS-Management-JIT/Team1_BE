package com.lms.backend.controller;

import com.lms.backend.dto.request.QuizQuestionRequest;
import com.lms.backend.dto.request.QuizSubmissionRequest;
import com.lms.backend.dto.response.QuizQuestionPublicResponse;
import com.lms.backend.dto.response.QuizQuestionResponse;
import com.lms.backend.dto.response.QuizSubmissionResponse;
import com.lms.backend.service.IQuizQuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz-questions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class QuizQuestionController {

    private final IQuizQuestionService quizQuestionService;

    // Tạo câu hỏi — dùng qua Postman khi soạn đề (chưa có giao diện soạn trên web)
    @PostMapping
    public ResponseEntity<QuizQuestionResponse> create(
            @Valid @RequestBody QuizQuestionRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quizQuestionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuizQuestionResponse> update(
            @PathVariable String id,
            @Valid @RequestBody QuizQuestionRequest request) {

        return ResponseEntity.ok(quizQuestionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        quizQuestionService.delete(id);
        return ResponseEntity.ok("Đã xoá câu hỏi thành công.");
    }

    // ⚠️ CÓ đáp án đúng — chỉ dùng để giảng viên tự kiểm tra lại đề đã soạn qua Postman,
    // KHÔNG được gọi từ giao diện học viên làm bài.
    @GetMapping("/lesson/{lessonId}/full")
    public ResponseEntity<List<QuizQuestionResponse>> getFullByLesson(
            @PathVariable String lessonId) {

        return ResponseEntity.ok(quizQuestionService.getFullByLessonId(lessonId));
    }

    // Danh sách công khai KHÔNG có đáp án đúng — Frontend dùng để hiển thị cho học viên làm bài
    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<QuizQuestionPublicResponse>> getPublicByLesson(
            @PathVariable String lessonId) {

        return ResponseEntity.ok(quizQuestionService.getPublicByLessonId(lessonId));
    }

    // Nộp bài quiz — trả về điểm số + đáp án đúng/sai từng câu (chỉ lộ đáp án SAU khi đã nộp)
    @PostMapping("/submit")
    public ResponseEntity<QuizSubmissionResponse> submit(
            @Valid @RequestBody QuizSubmissionRequest request) {

        return ResponseEntity.ok(quizQuestionService.submit(request));
    }
}