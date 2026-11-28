package com.financetracker.features.module.service;


import com.financetracker.features.module.model.CreateModuleRequest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.features.module.model.UpdateModuleRequest;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.repository.ModuleRepository;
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

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ValidationService validationService;
    private final ModuleRepository moduleRepository;
    private final ModuleGroupRepository moduleGroupRepository;
    private final QueryHelper<Module> queryHelper;

    @Audited(entityName = "MODULE", action = AuditAction.CREATE)
    @Transactional
    public ModuleResponse create(CreateModuleRequest request) {
        validationService.validate(request);

        var module = Module.builder()
                .name(request.getName())
                .build();
                
        if (request.getModuleGroupId() != null) {
            ModuleGroup group = moduleGroupRepository.findById(request.getModuleGroupId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module group not found"));
            module.setModuleGroup(group);
        }

        moduleRepository.save(module);

        return toModuleResponse(module);
    }

    public ModuleResponse get(Integer id) {
        var module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));
        return toModuleResponse(module);
    }

    public Page<ModuleResponse> list(int page, int size, String filter, String sort) {
        Page<Module> modules;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<Module> spec = queryHelper.buildSpecification(filter, sort);
        try {
            modules = moduleRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        List<ModuleResponse> moduleResponses = modules.getContent().stream()
                .map(this::toModuleResponse)
                .toList();
        return new PageImpl<>(moduleResponses, pageable, modules.getTotalElements());
    }

    @Audited(entityName = "MODULE", action = AuditAction.UPDATE)
    @Transactional
    public ModuleResponse update(Integer id, UpdateModuleRequest request) {
        validationService.validate(request);
        var module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));
        if (request.getName() != null) {
            module.setName(request.getName());
        }
        
        if (request.getModuleGroupId() != null) {
            ModuleGroup group = moduleGroupRepository.findById(request.getModuleGroupId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module group not found"));
            module.setModuleGroup(group);
        } else {
            module.setModuleGroup(null);
        }
        
        moduleRepository.save(module);
        return toModuleResponse(module);
    }

    @Audited(entityName = "MODULE", action = AuditAction.DELETE)
    public void delete(Integer id) {
        var module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));
        moduleRepository.delete(module);
    }

    private ModuleResponse toModuleResponse(Module module) {
        return ModuleResponse.builder()
                .id(module.getId())
                .name(module.getName())
                .moduleGroupId(module.getModuleGroup() != null ? module.getModuleGroup().getId() : null)
                .build();
    }
}
