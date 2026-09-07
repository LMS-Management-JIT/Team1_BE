package com.lms.backend.controller;

import com.lms.backend.dto.request.CourseProgressRequest;
import com.lms.backend.entity.CourseProgressEntity;
import com.lms.backend.repository.CourseProgressRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/course-progress")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CourseProgressController {

    private final CourseProgressRepository repository;

    @PostMapping("/save")
    public ResponseEntity<String> saveOrUpdate(@Valid @RequestBody CourseProgressRequest request) throws Exception {
        CourseProgressEntity existing = repository.findByStudentAndCourse(request.getStudentId(), request.getCourseId());

        if (existing != null) {
            existing.setProgress(request.getProgress());
            existing.setTotalLessons(request.getTotalLessons());
            existing.setCompletedLessons(request.getCompletedLessons());
            existing.setUpdatedAt(LocalDateTime.now());
            repository.saveOrUpdate(existing);
            return ResponseEntity.ok("Cập nhật tiến độ khóa học thành công.");
        } else {
            CourseProgressEntity newEntity = CourseProgressEntity.builder()
                    .studentId(request.getStudentId())
                    .courseId(request.getCourseId())
                    .progress(request.getProgress())
                    .totalLessons(request.getTotalLessons())
                    .completedLessons(request.getCompletedLessons())
                    .updatedAt(LocalDateTime.now())
                    .build();
            repository.saveOrUpdate(newEntity);
            return ResponseEntity.ok("Tạo mới tiến độ khóa học thành công.");
        }
    }
}