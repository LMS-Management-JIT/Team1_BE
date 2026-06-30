package com.lms.backend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Module {
    private String id;
    private String moduleCode;
    private String moduleName;
    private String description;
    private Boolean deleted;
    private String createdBy;
    private String updateBy;
    private LocalDateTime createdDate;
    private LocalDateTime updateDate;
}