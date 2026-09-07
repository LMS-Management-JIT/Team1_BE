package com.lms.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleTopicRequest {

    private String id;

    @NotBlank(message = "Module ID is required")
    private String moduleId;

    @NotBlank(message = "Topic ID is required")
    private String topicId;

    @NotNull(message = "Topic order is required")
    @Min(value = 1, message = "Topic order must be greater than 0")
    private Integer topicOrder;
}