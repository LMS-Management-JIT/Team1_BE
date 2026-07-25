package com.lms.backend.dto.request;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
public class AIChatRequest {

    private String topicId;

    private String lessonId;

    private String message;

    private List<AIChatHistoryMessage> history;
}
