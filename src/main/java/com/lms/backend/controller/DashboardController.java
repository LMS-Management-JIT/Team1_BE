package com.lms.backend.controller;

import com.lms.backend.dto.response.DashboardCourseProgressResponse;
import com.lms.backend.dto.response.DashboardCourseResponse;
import com.lms.backend.dto.response.DashboardTeacherResponse;
import com.lms.backend.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    @GetMapping("/students/{studentId}/courses")
    public List<DashboardCourseResponse> getStudentCourses(@PathVariable String studentId) {
        return dashboardService.getStudentCourses(studentId);
    }

    @GetMapping("/students/{studentId}/course-progress")
    public List<DashboardCourseProgressResponse> getStudentCourseProgress(@PathVariable String studentId) {
        return dashboardService.getStudentCourseProgress(studentId);
    }
    @GetMapping("/teachers")
    public List<DashboardTeacherResponse> getAllTeachers() {
        return dashboardService.getAllTeachers();
    }
    @GetMapping("/students/{studentId}/teachers")
    public List<DashboardTeacherResponse> getStudentTeachers(@PathVariable String studentId) {
        return dashboardService.getStudentTeachers(studentId);
    }
}