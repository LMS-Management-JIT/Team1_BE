package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIVideoAnalysisResponse {
    private String status;
    private boolean relevant;
    private String summary;
    private String extractedText;
    private String reason;
}
