package com.lms.backend.controller;

import com.lms.backend.dto.response.LessonSubmissionResponse;
import com.lms.backend.service.ILessonSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/lesson-submissions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class LessonSubmissionController {

    private final ILessonSubmissionService submissionService;

    // Nhận multipart/form-data — KHÔNG dùng @RequestBody JSON như các endpoint khác,
    // vì đây là upload file thật, không phải gửi dữ liệu dạng JSON.
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<LessonSubmissionResponse> submit(
            @RequestParam("studentId") String studentId,
            @RequestParam("lessonId") String lessonId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(submissionService.submit(studentId, lessonId, file));
    }

    @GetMapping("/student/{studentId}/lesson/{lessonId}")
    public ResponseEntity<LessonSubmissionResponse> getLatest(
            @PathVariable String studentId,
            @PathVariable String lessonId) {

        return ResponseEntity.ok(
                submissionService.getLatestByStudentAndLesson(studentId, lessonId)
        );
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<LessonSubmissionResponse>> getByStudent(
            @PathVariable String studentId) {

        return ResponseEntity.ok(submissionService.getByStudentId(studentId));
    }
}
