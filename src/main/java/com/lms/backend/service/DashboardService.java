
package com.lms.backend.service;
import com.lms.backend.entity.CourseEntity;
import com.lms.backend.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final CourseRepository courseRepository;

    public DashboardService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    /**
     * Lấy danh sách khóa học cho Dashboard
     */
    public List<CourseEntity> getCourses() throws Exception {
        return courseRepository.findAll();
    }
}