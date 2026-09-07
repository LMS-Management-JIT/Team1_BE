package com.lms.backend.dto.request;

import lombok.Data;

@Data
public class AIChatHistoryMessage {
    private String role;
    private String content;
}