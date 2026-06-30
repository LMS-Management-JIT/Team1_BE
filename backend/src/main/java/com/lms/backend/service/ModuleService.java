package com.lms.backend.service;

import com.lms.backend.dto.request.ModuleRequest;
import com.lms.backend.dto.response.ModuleResponse;
import java.util.List;

public interface ModuleService {
    ModuleResponse createModule(ModuleRequest request);
    ModuleResponse updateModule(String moduleId, ModuleRequest request);
    ModuleResponse getModuleById(String moduleId);
    List<ModuleResponse> getAllModules();
    void deleteModule(String moduleId);
}