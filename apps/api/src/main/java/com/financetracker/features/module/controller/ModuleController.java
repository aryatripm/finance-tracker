package com.financetracker.features.module.controller;

import com.financetracker.features.module.model.CreateModuleRequest;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.features.module.model.UpdateModuleRequest;
import com.financetracker.features.module.service.ModuleService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @PreAuthorize("hasAuthority('MODULES_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ModuleResponse> create(@RequestBody CreateModuleRequest request) {
        ModuleResponse response = moduleService.create(request);
        return WebResponse.<ModuleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ModuleResponse> get(@PathVariable Integer id) {
        ModuleResponse response = moduleService.get(id);
        return WebResponse.<ModuleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<ModuleResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                  @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                  @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                  @RequestParam(value = "sort", required = false, defaultValue = "id") String sort) {
        Page<ModuleResponse> responses = moduleService.list(page, size, filter, sort);
        return WebResponse.<List<ModuleResponse>>builder()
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
    public WebResponse<ModuleResponse> update(@PathVariable Integer id, @RequestBody UpdateModuleRequest request) {
        ModuleResponse response = moduleService.update(id, request);
        return WebResponse.<ModuleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MODULES_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id) {
        moduleService.delete(id);
        return WebResponse.<String>builder().data("Deleted").build();
    }
}
