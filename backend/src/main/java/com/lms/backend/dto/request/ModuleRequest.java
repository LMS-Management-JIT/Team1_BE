package com.lms.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleRequest {
    @NotBlank(message = "Module code is required")
    @Size(max = 50, message = "Module code must not exceed 50 characters")
    private String moduleCode;

    @NotBlank(message = "Module name is required")
    @Size(max = 150, message = "Module name must not exceed 150 characters")
    private String moduleName;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Boolean deleted;

    private String createdBy;

    private String updateBy;
}