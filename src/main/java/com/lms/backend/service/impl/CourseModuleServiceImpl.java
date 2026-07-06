package com.lms.backend.service.impl;

import com.lms.backend.dto.request.CourseModuleRequest;
import com.lms.backend.dto.response.CourseModuleResponse;
import com.lms.backend.entity.CourseModuleEntity;
import com.lms.backend.mapper.CourseModuleMapper;
import com.lms.backend.repository.CourseModuleRepository;
import com.lms.backend.service.ICourseModuleService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException; // Đã đổi sang exception có sẵn của Java
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseModuleServiceImpl implements ICourseModuleService {

    private final CourseModuleRepository repository;
    private final CourseModuleMapper mapper;

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        } else if (authentication != null && authentication.getPrincipal() instanceof String principalName && !"anonymousUser".equals(principalName)) {
            return principalName;
        }
        return "system";
    }

    @Override
    @SneakyThrows
    public String create(CourseModuleRequest request) {
        String currentUser = request.getCreatedBy() != null ? request.getCreatedBy() : getCurrentUserEmail();
        CourseModuleEntity entity = mapper.toEntity(request);

        entity.setCreateDate(LocalDateTime.now());
        entity.setUpdateDate(LocalDateTime.now());
        entity.setCreatedBy(currentUser);
        entity.setUpdatedBy(currentUser);

        return repository.save(entity);
    }

    @Override
    @SneakyThrows
    public CourseModuleResponse getById(String id) {
        CourseModuleEntity entity = repository.findById(id)
                // SỬ DỤNG NoSuchElementException ĐỂ KÍCH HOẠT LỖI 404
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy CourseModule hoặc đã bị xóa!"));
        return mapper.toResponse(entity);
    }

    @Override
    @SneakyThrows
    public List<CourseModuleResponse> getAll() {
        return repository.findAll().stream()
                .filter(e -> !Boolean.TRUE.equals(e.getDeleted()))
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @SneakyThrows
    public String update(String id, CourseModuleRequest request) {
        CourseModuleEntity entity = repository.findById(id)
                // SỬ DỤNG NoSuchElementException ĐỂ KÍCH HOẠT LỖI 404
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy CourseModule để cập nhật!"));

        String currentUser = request.getUpdatedBy() != null ? request.getUpdatedBy() : getCurrentUserEmail();

        mapper.updateEntityFromRequest(request, entity);
        entity.setUpdateDate(LocalDateTime.now());
        entity.setUpdatedBy(currentUser);

        return repository.update(id, entity);
    }

    @Override
    @SneakyThrows
    public String delete(String id, String deletedBy) {
        repository.findById(id)
                // SỬ DỤNG NoSuchElementException ĐỂ KÍCH HOẠT LỖI 404
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy CourseModule để xóa!"));

        String user = deletedBy != null ? deletedBy : getCurrentUserEmail();
        return repository.softDelete(id, user);
    }
}