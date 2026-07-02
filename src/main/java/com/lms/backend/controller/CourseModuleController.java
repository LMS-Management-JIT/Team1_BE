package com.lms.backend.controller;

import com.lms.backend.dto.request.CourseModuleRequest;
import com.lms.backend.dto.response.CourseModuleResponse;
import com.lms.backend.service.ICourseModuleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-modules")
@RequiredArgsConstructor
@Validated
public class CourseModuleController {

    private final ICourseModuleService courseModuleService;

    @PostMapping
    public ResponseEntity<CourseModuleResponse> create(@Valid @RequestBody CourseModuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseModuleService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<CourseModuleResponse>> getAll() {
        return ResponseEntity.ok(courseModuleService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseModuleResponse> getById(@PathVariable @NotBlank String id) {
        return ResponseEntity.ok(courseModuleService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseModuleResponse> update(
            @PathVariable @NotBlank String id,
            @Valid @RequestBody CourseModuleRequest request) {
        return ResponseEntity.ok(courseModuleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @NotBlank String id) {
        courseModuleService.delete(id);
        return ResponseEntity.noContent().build();
    }

}