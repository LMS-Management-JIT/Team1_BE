package com.lms.backend.service;

import com.lms.backend.dto.response.DashboardCourseProgressResponse;
import com.lms.backend.dto.response.DashboardCourseResponse;
import com.lms.backend.dto.response.DashboardTeacherResponse;

import java.util.List;

public interface IDashboardService {
    List<DashboardCourseResponse> getStudentCourses(String studentId) throws Exception;

    List<DashboardCourseProgressResponse> getStudentCourseProgress(String studentId) throws Exception;

    List<DashboardTeacherResponse> getStudentTeachers(String studentId) throws Exception;
}
