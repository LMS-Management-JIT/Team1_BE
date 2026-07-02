package com.lms.backend.service.impl;

import com.lms.backend.dto.request.ModuleRequest;
import com.lms.backend.dto.response.ModuleResponse;
import com.lms.backend.entity.ModuleEntity;
import com.lms.backend.mapper.ModuleMapper;
import com.lms.backend.repository.ModuleRepository;
import com.lms.backend.service.IModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModuleServiceImpl implements IModuleService {

    private final ModuleRepository moduleRepository;
    private final ModuleMapper moduleMapper;

    // Helper lấy email người đang đăng nhập (như trong ClassServiceImpl)
    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        } else if (authentication != null && authentication.getPrincipal() instanceof String principalName && !"anonymousUser".equals(principalName)) {
            return principalName;
        }
        return "system"; // Mặc định nếu test không có auth
    }

    @Override
    public long countModules() throws Exception {
        return moduleRepository.countActive();
    }

    @Override
    public String createModule(ModuleRequest request) throws Exception {
        String currentUser = request.getRequestedBy() != null ? request.getRequestedBy() : getCurrentUserEmail();

        ModuleEntity entity = moduleMapper.toEntity(request);
        entity.setCreateDate(LocalDateTime.now());
        entity.setUpdateDate(LocalDateTime.now());
        entity.setCreatedBy(currentUser);
        entity.setUpdateBy(currentUser);

        return moduleRepository.save(entity);
    }

    @Override
    public List<ModuleResponse> getAllModules() throws Exception {
        List<ModuleEntity> entities = moduleRepository.findAllActive();
        return entities.stream().map(moduleMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public ModuleResponse getModuleById(String id) throws Exception {
        ModuleEntity entity = moduleRepository.findById(id);
        if (entity == null || entity.isDeleted()) {
            throw new IllegalArgumentException("Không tìm thấy Module hoặc Module đã bị xóa!");
        }
        return moduleMapper.toResponse(entity);
    }

    @Override
    public String updateModule(String id, ModuleRequest request) throws Exception {
        ModuleEntity existingEntity = moduleRepository.findById(id);
        if (existingEntity == null || existingEntity.isDeleted()) {
            throw new IllegalArgumentException("Không tìm thấy Module để cập nhật!");
        }

        String currentUser = request.getRequestedBy() != null ? request.getRequestedBy() : getCurrentUserEmail();

        moduleMapper.updateEntityFromRequest(request, existingEntity);
        existingEntity.setUpdateDate(LocalDateTime.now());
        existingEntity.setUpdateBy(currentUser);

        return moduleRepository.update(id, existingEntity);
    }

    @Override
    public String deleteModule(String id, String deletedBy) throws Exception {
        ModuleEntity existingEntity = moduleRepository.findById(id);
        if (existingEntity == null) {
            throw new IllegalArgumentException("Không tìm thấy Module để xóa!");
        }

        String user = deletedBy != null ? deletedBy : getCurrentUserEmail();
        return moduleRepository.softDelete(id, user);
    }
}