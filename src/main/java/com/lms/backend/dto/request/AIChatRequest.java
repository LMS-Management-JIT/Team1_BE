package com.lms.backend.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
public class AIChatRequest {

    private String lessonId;

    private String userId;

    private String message;
}