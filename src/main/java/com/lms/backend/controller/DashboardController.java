package com.lms.backend.controller;

import com.lms.backend.entity.CourseEntity;
import com.lms.backend.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/courses")
    public List<CourseEntity> getCourses() throws Exception {
        return dashboardService.getCourses();
    }
}