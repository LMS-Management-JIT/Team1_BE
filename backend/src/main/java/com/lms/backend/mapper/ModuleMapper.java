package com.lms.backend.mapper;

import com.lms.backend.dto.request.ModuleRequest;
import com.lms.backend.dto.response.ModuleResponse;
import com.lms.backend.entity.Module;
import org.springframework.stereotype.Component;

@Component
public class ModuleMapper {

    public Module toEntity(ModuleRequest request) {
        if (request == null) {
            return null;
        }
        return Module.builder()
                .moduleCode(request.getModuleCode())
                .moduleName(request.getModuleName())
                .description(request.getDescription())
                .deleted(request.getDeleted() != null ? request.getDeleted() : false)
                .createdBy(request.getCreatedBy())
                .updateBy(request.getUpdateBy())
                .build();
    }

    public ModuleResponse toResponse(Module module) {
        if (module == null) {
            return null;
        }
        return ModuleResponse.builder()
                .id(module.getId())
                .moduleCode(module.getModuleCode())
                .moduleName(module.getModuleName())
                .description(module.getDescription())
                .deleted(module.getDeleted())
                .createdBy(module.getCreatedBy())
                .updateBy(module.getUpdateBy())
                .createdDate(module.getCreatedDate())
                .updateDate(module.getUpdateDate())
                .build();
    }

    public void updateEntity(Module module, ModuleRequest request) {
        module.setModuleCode(request.getModuleCode());
        module.setModuleName(request.getModuleName());
        module.setDescription(request.getDescription());
        if (request.getDeleted() != null) {
            module.setDeleted(request.getDeleted());
        }
        module.setUpdateBy(request.getUpdateBy());
    }
}