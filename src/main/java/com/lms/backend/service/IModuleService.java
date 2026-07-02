package com.lms.backend.service;

import com.lms.backend.dto.request.ModuleRequest;
import com.lms.backend.dto.response.ModuleResponse;

import java.util.List;

public interface IModuleService {
    long countModules() throws Exception;

    String createModule(ModuleRequest request) throws Exception;

    List<ModuleResponse> getAllModules() throws Exception;

    ModuleResponse getModuleById(String id) throws Exception;

    String updateModule(String id, ModuleRequest request) throws Exception;

    String deleteModule(String id, String deletedBy) throws Exception;
}