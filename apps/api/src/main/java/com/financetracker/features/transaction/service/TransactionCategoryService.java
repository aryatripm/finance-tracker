package com.financetracker.features.transaction.service;

import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.transaction.model.CreateTransactionCategoryRequest;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.TransactionCategoryResponse;
import com.financetracker.features.transaction.model.UpdateTransactionCategoryRequest;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TransactionCategoryService {

    private final ValidationService validationService;
    private final TransactionCategoryRepository transactionCategoryRepository;
    private final UserRepository userRepository;
    private final QueryHelper<TransactionCategory> queryHelper;

    @Audited(entityName = "TRANSACTION_CATEGORY", action = AuditAction.CREATE)
    public TransactionCategoryResponse create(CreateTransactionCategoryRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        var transactionCategory = TransactionCategory.builder()
                .name(request.getName())
                .icon(request.getIcon())
                .user(user)
                .budget(request.getBudget())
                .build();

        if (request.getParentId() != null && request.getParentId() > 0) {
            var parent = resolveOwnedParentCategory(request.getParentId(), user);
            transactionCategory.setParent(parent);
        }

        transactionCategoryRepository.save(transactionCategory);

        return toTransactionCategoryResponse(transactionCategory);
    }

    public TransactionCategoryResponse get(Integer id, Principal user) {
        var transactionCategory = transactionCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction category not found"));

        User currentUser = resolveUser(user);

        if (!transactionCategory.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this category");
        }

        return toTransactionCategoryResponse(transactionCategory);
    }

    public Page<TransactionCategoryResponse> list(int page, int size, String filter, String sort, Principal principal) {

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<TransactionCategory> transactionCategories;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<TransactionCategory> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            transactionCategories = transactionCategoryRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<TransactionCategoryResponse> transactionCategoryResponses = transactionCategories.getContent().stream()
                .map(this::toTransactionCategoryResponse)
                .toList();
        return new PageImpl<>(transactionCategoryResponses, pageable, transactionCategories.getTotalElements());
    }

    public Page<TransactionCategoryResponse> listParent(int page, int size, String filter, String sort, Principal principal) {

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<TransactionCategory> transactionCategories;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<TransactionCategory> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) -> {
                    return query != null ? query.where(
                            criteriaBuilder.equal(root.join("user").get("id"), user.getId()),
                            criteriaBuilder.isNull(root.get("parent"))
                    ).getRestriction() : null;
                }
        );

        try {
            transactionCategories = transactionCategoryRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<TransactionCategoryResponse> transactionCategoryResponses = transactionCategories.getContent().stream()
                .map(this::toTransactionCategoryResponse)
                .toList();
        return new PageImpl<>(transactionCategoryResponses, pageable, transactionCategories.getTotalElements());
    }

    @Audited(entityName = "TRANSACTION_CATEGORY", action = AuditAction.UPDATE)
    @Transactional
    public TransactionCategoryResponse update(Integer id, UpdateTransactionCategoryRequest request, Principal user) {
        validationService.validate(request);
        var transactionCategory = transactionCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction category not found"));

        User currentUser = resolveUser(user);

        if (!transactionCategory.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this category");
        }

        if (request.getName() != null) {
            transactionCategory.setName(request.getName());
        }

        if (request.getIcon() != null) {
            transactionCategory.setIcon(request.getIcon());
        }

        if (request.getParentId() != null && request.getParentId() > 0) {
            var parent = resolveOwnedParentCategory(request.getParentId(), currentUser);
            if (parent.getId().equals(transactionCategory.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A category cannot be its own parent");
            }
            if (parent.getParent() != null && parent.getParent().getId().equals(transactionCategory.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A category cannot be a parent of its own child");
            }
            if (transactionCategory.getChildren() != null) {
                for (TransactionCategory child : transactionCategory.getChildren()) {
                    if (child.getId().equals(parent.getId())) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A category cannot be a child of its own parent");
                    }
                }
            }
            transactionCategory.setParent(parent);
        } else {
            transactionCategory.setParent(null);
        }

        if (request.getBudget() != null) {
            transactionCategory.setBudget(request.getBudget());
        }

        transactionCategoryRepository.save(transactionCategory);
        return toTransactionCategoryResponse(transactionCategory);
    }

    @Audited(entityName = "TRANSACTION_CATEGORY", action = AuditAction.DELETE)
    public void delete(Integer id, Principal user) {
        var transactionCategory = transactionCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction category not found"));

        User currentUser = resolveUser(user);

        if (!transactionCategory.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this category");
        }

        transactionCategoryRepository.delete(transactionCategory);
    }

    private User resolveUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
    }

    private TransactionCategory resolveOwnedParentCategory(Integer parentId, User user) {
        var parent = transactionCategoryRepository.findById(parentId).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Parent category not found")
        );
        if (parent.getUser() != null && !parent.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to use this parent category");
        }
        return parent;
    }

    private TransactionCategoryResponse toTransactionCategoryResponse(TransactionCategory transactionCategory) {
        TransactionCategoryResponse response = TransactionCategoryResponse.builder()
                .id(transactionCategory.getId())
                .name(transactionCategory.getName())
                .icon(transactionCategory.getIcon())
                .user(
                        UserResponse.builder()
                                .id(transactionCategory.getUser().getId().toString())
                                .username(transactionCategory.getUser().getUsername())
                                .email(transactionCategory.getUser().getEmail())
                                .role(transactionCategory.getUser().getRole() != null
                                        ? RoleResponse.builder().id(transactionCategory.getUser().getRole().getId()).name(transactionCategory.getUser().getRole().getName()).build()
                                        : null)
                                .build()
                )
                .budget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().toPlainString() : null)
                .build();
        if (transactionCategory.getParent() != null) {
            response.setParent(
                    TransactionCategoryResponse.builder()
                            .id(transactionCategory.getParent().getId())
                            .name(transactionCategory.getParent().getName())
                            .icon(transactionCategory.getParent().getIcon())
                            .budget(transactionCategory.getParent().getBudget() != null ? transactionCategory.getParent().getBudget().toPlainString() : null)
                            .build()
            );
        }
        if (transactionCategory.getChildren() != null && !transactionCategory.getChildren().isEmpty()) {
            List<TransactionCategory> childrenCopy = new ArrayList<>(transactionCategory.getChildren());
            response.setChildren(
                    childrenCopy.stream()
                            .map(child -> TransactionCategoryResponse.builder()
                                    .id(child.getId())
                                    .name(child.getName())
                                    .icon(child.getIcon())
                                    .budget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                                    .build())
                            .toList());
        }
        return response;
    }

    private TransactionCategoryResponse toTransactionCategoryParentResponse(TransactionCategory transactionCategory) {
        TransactionCategoryResponse response = TransactionCategoryResponse.builder()
                .id(transactionCategory.getId())
                .name(transactionCategory.getName())
                .icon(transactionCategory.getIcon())
                .user(
                        UserResponse.builder()
                                .id(transactionCategory.getUser().getId().toString())
                                .username(transactionCategory.getUser().getUsername())
                                .email(transactionCategory.getUser().getEmail())
                                .role(transactionCategory.getUser().getRole() != null
                                        ? RoleResponse.builder().id(transactionCategory.getUser().getRole().getId()).name(transactionCategory.getUser().getRole().getName()).build()
                                        : null)
                                .build()
                )
                .budget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().toPlainString() : null)
                .build();
        if (transactionCategory.getChildren() != null && !transactionCategory.getChildren().isEmpty()) {
            List<TransactionCategory> childrenCopy = new ArrayList<>(transactionCategory.getChildren());
            response.setChildren(
                    childrenCopy.stream()
                            .map(child -> TransactionCategoryResponse.builder()
                                    .id(child.getId())
                                    .name(child.getName())
                            .icon(child.getIcon())
                            .budget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                            .children(child.getChildren() != null ? child.getChildren().stream()
                                    .map(this::toTransactionCategoryParentResponse)
                                    .toList() : null)
                            .build())
                            .toList());
        }
        return response;
    }

}
