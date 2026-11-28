package com.financetracker.features.menu.controller;

import com.financetracker.features.menu.model.CreateMenuRequest;
import com.financetracker.features.menu.model.MenuResponse;
import com.financetracker.features.menu.model.UpdateMenuRequest;
import com.financetracker.features.menu.model.SidebarResponse;
import com.financetracker.features.menu.service.MenuService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @PreAuthorize("hasAuthority('MENUS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<MenuResponse> create(@RequestBody CreateMenuRequest request) {
        MenuResponse response = menuService.create(request);
        return WebResponse.<MenuResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MENUS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<MenuResponse> get(@PathVariable Integer id, Principal user) {
        MenuResponse response = menuService.get(id, user);
        return WebResponse.<MenuResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MENUS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<MenuResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                Principal user) {
        Page<MenuResponse> responses = menuService.list(page, size, filter, sort, user);
        return WebResponse.<List<MenuResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('MENUS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/parent", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<SidebarResponse>> listParent(Principal user) {
        List<SidebarResponse> responses = menuService.listParent(user);
        return WebResponse.<List<SidebarResponse>>builder()
                .data(responses)
                .build();
    }

    @PreAuthorize("hasAuthority('MENUS_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<MenuResponse> update(@PathVariable Integer id, @RequestBody UpdateMenuRequest request) {
        MenuResponse response = menuService.update(id, request);
        return WebResponse.<MenuResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('MENUS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id) {
        menuService.delete(id);
        return WebResponse.<String>builder().data("Deleted").build();
    }
}
