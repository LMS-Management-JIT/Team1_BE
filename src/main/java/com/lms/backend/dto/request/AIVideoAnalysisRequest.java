package com.lms.backend.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class AIVideoAnalysisRequest {
    private String lessonId;
    private List<String> frames;
}
