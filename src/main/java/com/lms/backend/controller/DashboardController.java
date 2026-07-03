package com.lms.backend.controller;

import com.lms.backend.dto.response.DashboardCourseProgressResponse;
import com.lms.backend.dto.response.DashboardCourseResponse;
import com.lms.backend.dto.response.DashboardTeacherResponse;
import com.lms.backend.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin("*")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    @GetMapping("/students/{studentId}/courses")
    public List<DashboardCourseResponse> getStudentCourses(@PathVariable String studentId) throws Exception {
        return dashboardService.getStudentCourses(studentId);
    }

    @GetMapping("/students/{studentId}/course-progress")
    public List<DashboardCourseProgressResponse> getStudentCourseProgress(@PathVariable String studentId) throws Exception {
        return dashboardService.getStudentCourseProgress(studentId);
    }

    @GetMapping("/students/{studentId}/teachers")
    public List<DashboardTeacherResponse> getStudentTeachers(@PathVariable String studentId) throws Exception {
        return dashboardService.getStudentTeachers(studentId);
    }
}
