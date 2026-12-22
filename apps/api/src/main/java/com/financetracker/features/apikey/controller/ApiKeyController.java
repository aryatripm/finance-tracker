package com.financetracker.features.apikey.controller;

import com.financetracker.features.apikey.model.ApiKeyResponse;
import com.financetracker.features.apikey.model.CreateApiKeyRequest;
import com.financetracker.features.apikey.service.ApiKeyService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/api-keys")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ApiKeyResponse> create(@Valid @RequestBody CreateApiKeyRequest req, Authentication auth) {
        ApiKeyResponse response = apiKeyService.create(req, auth);
        return WebResponse.<ApiKeyResponse>builder().data(response).build();
    }

    @PostMapping(path = "/rotate", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ApiKeyResponse> rotate(@Valid @RequestBody CreateApiKeyRequest req, Principal principal) {
        ApiKeyResponse response = apiKeyService.rotate(req, principal);
        return WebResponse.<ApiKeyResponse>builder().data(response).build();
    }

    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<ApiKeyResponse> get(Principal principal) {
        ApiKeyResponse response = apiKeyService.get(principal);
        return WebResponse.<ApiKeyResponse>builder().data(response).build();
    }

    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<ApiKeyResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                  @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                  @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                  @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                    Principal principal
                                                  ) {
        Page<ApiKeyResponse> responses = apiKeyService.list(page, size, filter, sort, principal);
        return WebResponse.<List<ApiKeyResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @DeleteMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> revoke(@RequestParam("key") String key, Principal principal) {
        apiKeyService.revoke(key, principal);
        return WebResponse.<String>builder().data("Deleted").build();
    }
}
