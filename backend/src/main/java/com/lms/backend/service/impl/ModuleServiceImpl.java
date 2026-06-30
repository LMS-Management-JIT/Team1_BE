package com.lms.backend.service.impl;

import com.lms.backend.dto.request.ModuleRequest;
import com.lms.backend.dto.response.ModuleResponse;
import com.lms.backend.entity.Module;
import com.lms.backend.mapper.ModuleMapper;
import com.lms.backend.repository.ModuleRepository;
import com.lms.backend.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final ModuleMapper moduleMapper;

    @Override
    public ModuleResponse createModule(ModuleRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Module module = moduleMapper.toEntity(request);
        module.setCreatedDate(now);
        module.setUpdateDate(now);

        Module savedModule = moduleRepository.save(module);
        return moduleMapper.toResponse(savedModule);
    }

    @Override
    public ModuleResponse getModuleById(String moduleId) {
        Module module = getExistingModule(moduleId);
        return moduleMapper.toResponse(module);
    }

    @Override
    public List<ModuleResponse> getAllModules() {
        return moduleRepository.findAll()
                .stream()
                .map(moduleMapper::toResponse)
                .toList();
    }

    @Override
    public ModuleResponse updateModule(String moduleId, ModuleRequest request) {
        Module module = getExistingModule(moduleId);
        moduleMapper.updateEntity(module, request);
        module.setUpdateDate(LocalDateTime.now());

        Module updatedModule = moduleRepository.save(module);
        return moduleMapper.toResponse(updatedModule);
    }

    @Override
    public void deleteModule(String moduleId) {
        getExistingModule(moduleId);
        moduleRepository.deleteById(moduleId);
    }

    private Module getExistingModule(String moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NoSuchElementException("Module not found with id: " + moduleId));
    }
}