package com.financetracker.features.module.service;

import com.financetracker.features.module.model.CreateModuleGroupRequest;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.ModuleGroupResponse;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.features.module.model.UpdateModuleGroupRequest;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModuleGroupService {

    private final ValidationService validationService;
    private final ModuleGroupRepository moduleGroupRepository;
    private final QueryHelper<ModuleGroup> queryHelper;

    @Audited(entityName = "MODULE_GROUP", action = AuditAction.CREATE)
    public ModuleGroupResponse create(CreateModuleGroupRequest request) {
        validationService.validate(request);

        var moduleGroup = ModuleGroup.builder()
                .name(request.getName())
                .icon(request.getIcon())
                .dashboardUrl(request.getDashboardUrl())
                .build();

        moduleGroupRepository.save(moduleGroup);

        return toModuleGroupResponse(moduleGroup);
    }

    public ModuleGroupResponse get(Integer id) {
        var moduleGroup = moduleGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module group not found"));
        return toModuleGroupResponse(moduleGroup);
    }

    public Page<ModuleGroupResponse> list(int page, int size, String filter, String sort) {
        Page<ModuleGroup> moduleGroups;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<ModuleGroup> spec = queryHelper.buildSpecification(filter, sort);
        try {
            moduleGroups = moduleGroupRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        List<ModuleGroupResponse> moduleGroupResponses = moduleGroups.getContent().stream()
                .map(this::toModuleGroupResponse)
                .toList();
        return new PageImpl<>(moduleGroupResponses, pageable, moduleGroups.getTotalElements());
    }

    @Audited(entityName = "MODULE_GROUP", action = AuditAction.UPDATE)
    @Transactional
    public ModuleGroupResponse update(Integer id, UpdateModuleGroupRequest request) {
        validationService.validate(request);
        var moduleGroup = moduleGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module group not found"));
        
        if (request.getName() != null) moduleGroup.setName(request.getName());
        if (request.getIcon() != null) moduleGroup.setIcon(request.getIcon());
        if (request.getDashboardUrl() != null) moduleGroup.setDashboardUrl(request.getDashboardUrl());
        
        moduleGroupRepository.save(moduleGroup);
        return toModuleGroupResponse(moduleGroup);
    }

    @Audited(entityName = "MODULE_GROUP", action = AuditAction.DELETE)
    public void delete(Integer id) {
        var moduleGroup = moduleGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module group not found"));
        moduleGroupRepository.delete(moduleGroup);
    }

    private ModuleGroupResponse toModuleGroupResponse(ModuleGroup moduleGroup) {
        return ModuleGroupResponse.builder()
                .id(moduleGroup.getId())
                .name(moduleGroup.getName())
                .icon(moduleGroup.getIcon())
                .dashboardUrl(moduleGroup.getDashboardUrl())
                .modules(moduleGroup.getModules() != null ? moduleGroup.getModules().stream().map(sub -> 
                    ModuleResponse.builder()
                        .id(sub.getId())
                        .name(sub.getName())
                        .moduleGroupId(moduleGroup.getId())
                        .build()
                ).collect(Collectors.toList()) : null)
                .build();
    }
}
