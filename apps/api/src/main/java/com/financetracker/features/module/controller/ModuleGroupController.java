package com.financetracker.features.module.controller;

import com.financetracker.features.module.model.CreateModuleGroupRequest;
import com.financetracker.features.module.model.ModuleGroupResponse;
import com.financetracker.features.module.model.UpdateModuleGroupRequest;
import com.financetracker.features.module.service.ModuleGroupService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/module-groups")
@RequiredArgsConstructor
public class ModuleGroupController {

    private final ModuleGroupService moduleGroupService;

    @PreAuthorize("hasAuthority('MODULES_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ModuleGroupResponse> create(@RequestBody CreateModuleGroupRequest request) {
        ModuleGroupResponse response = moduleGroupService.create(request);
        return WebResponse.<ModuleGroupResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ModuleGroupResponse> get(@PathVariable Integer id) {
        ModuleGroupResponse response = moduleGroupService.get(id);
        return WebResponse.<ModuleGroupResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<ModuleGroupResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                       @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                       @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                       @RequestParam(value = "sort", required = false, defaultValue = "id") String sort) {
        Page<ModuleGroupResponse> responses = moduleGroupService.list(page, size, filter, sort);
        return WebResponse.<List<ModuleGroupResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('MODULES_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ModuleGroupResponse> update(@PathVariable Integer id, @RequestBody UpdateModuleGroupRequest request) {
        ModuleGroupResponse response = moduleGroupService.update(id, request);
        return WebResponse.<ModuleGroupResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id) {
        moduleGroupService.delete(id);
        return WebResponse.<String>builder().data("Deleted").build();
    }
}
