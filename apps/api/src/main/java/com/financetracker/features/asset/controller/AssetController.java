package com.financetracker.features.asset.controller;

import com.financetracker.features.asset.model.*;
import com.financetracker.features.asset.service.AssetService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @PreAuthorize("hasAuthority('ASSETS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<AssetResponse> create(@Valid @RequestBody CreateAssetRequest request, Principal user) {
        AssetResponse response = assetService.create(request, user);
        return WebResponse.<AssetResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ASSETS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<AssetResponse> get(@PathVariable Integer id, Principal user) {
        AssetResponse response = assetService.get(id, user);
        return WebResponse.<AssetResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ASSETS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<AssetResponse>> list(
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
            @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
            Principal user) {
        Page<AssetResponse> responses = assetService.list(page, size, filter, sort, user);
        return WebResponse.<List<AssetResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('ASSETS_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<AssetResponse> update(@PathVariable Integer id, @Valid @RequestBody UpdateAssetRequest request, Principal user) {
        AssetResponse response = assetService.update(id, request, user);
        return WebResponse.<AssetResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ASSETS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id, Principal user) {
        assetService.delete(id, user);
        return WebResponse.<String>builder().data("Deleted").build();
    }

    @PreAuthorize("hasAuthority('ASSETS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<AssetSummaryResponse> summary(Principal user) {
        AssetSummaryResponse response = assetService.getSummary(user);
        return WebResponse.<AssetSummaryResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ASSETS_UPDATE') or hasRole('ADMIN')")
    @PostMapping(path = "/refresh-prices", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<AssetPriceRefreshResponse> refreshPrices(
            @RequestParam(value = "force", required = false, defaultValue = "false") boolean force,
            Principal user) {
        AssetPriceRefreshResponse response = assetService.refreshPrices(user, force);
        return WebResponse.<AssetPriceRefreshResponse>builder().data(response).build();
    }
}
