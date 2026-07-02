package com.lms.backend.mapper;

import com.lms.backend.dto.request.CourseModuleRequest;
import com.lms.backend.dto.response.CourseModuleResponse;
import com.lms.backend.entity.CourseModuleEntity;
import org.springframework.stereotype.Component;

@Component
public class CourseModuleMapper {

    public CourseModuleEntity toEntity(CourseModuleRequest request) {
        if (request == null) return null;
        return CourseModuleEntity.builder()
                .courseId(request.getCourseId())
                .moduleId(request.getModuleId())
                .deleted(request.getDeleted() != null ? request.getDeleted() : false)
                .createdBy(request.getCreatedBy())
                .updatedBy(request.getUpdatedBy())
                .build();
    }

    public CourseModuleResponse toResponse(CourseModuleEntity entity) {
        if (entity == null) return null;
        return CourseModuleResponse.builder()
                .id(entity.getId())
                .courseId(entity.getCourseId())
                .moduleId(entity.getModuleId())
                .deleted(entity.getDeleted())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .createDate(entity.getCreateDate())
                .updateDate(entity.getUpdateDate())
                .build();
    }

    public void updateEntity(CourseModuleEntity entity, CourseModuleRequest request) {
        entity.setCourseId(request.getCourseId());
        entity.setModuleId(request.getModuleId());
        if (request.getDeleted() != null) {
            entity.setDeleted(request.getDeleted());
        }
        entity.setUpdatedBy(request.getUpdatedBy());
    }

}