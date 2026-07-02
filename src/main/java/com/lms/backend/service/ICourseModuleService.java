package com.lms.backend.service;

import com.lms.backend.dto.request.CourseModuleRequest;
import com.lms.backend.dto.response.CourseModuleResponse;

import java.util.List;

public interface ICourseModuleService {
    CourseModuleResponse create(CourseModuleRequest request);
    CourseModuleResponse getById(String id);
    List<CourseModuleResponse> getAll();
    CourseModuleResponse update(String id, CourseModuleRequest request);

    void delete(String id);
}