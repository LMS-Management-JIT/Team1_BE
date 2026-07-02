package com.lms.backend.service.impl;

import com.lms.backend.dto.request.CourseModuleRequest;
import com.lms.backend.dto.response.CourseModuleResponse;
import com.lms.backend.entity.CourseModuleEntity;
import com.lms.backend.mapper.CourseModuleMapper;
import com.lms.backend.repository.CourseModuleRepository;
import com.lms.backend.service.ICourseModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class CourseModuleServiceImpl implements ICourseModuleService {

    private final CourseModuleRepository repository;
    private final CourseModuleMapper mapper;

    @Override
    public CourseModuleResponse create(CourseModuleRequest request) {
        LocalDateTime now = LocalDateTime.now();
        CourseModuleEntity entity = mapper.toEntity(request);
        entity.setCreateDate(now);
        entity.setUpdateDate(now);

        CourseModuleEntity saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Override
    public CourseModuleResponse getById(String id) {
        return mapper.toResponse(getExistingEntity(id));
    }

    @Override
    public List<CourseModuleResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public CourseModuleResponse update(String id, CourseModuleRequest request) {
        CourseModuleEntity entity = getExistingEntity(id);
        mapper.updateEntity(entity, request);
        entity.setUpdateDate(LocalDateTime.now());

        CourseModuleEntity updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    @Override
    public void delete(String id) {
        getExistingEntity(id);
        repository.deleteById(id);
    }

    private CourseModuleEntity getExistingEntity(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy CourseModule với ID: " + id));
    }

}