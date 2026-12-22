package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.CreateTransactionCategoryRequest;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.UpdateTransactionCategoryRequest;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionCategoryServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionCategoryService service;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void contextLoads() {
        assertNotNull(service);
    }

    @Test
    void testGetAndDelete_WorksWithStandardPrincipalName() {
        Role role = roleRepository.save(Role.builder().name("CAT_ROLE_" + UUID.randomUUID()).build());
        User user = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("catuser_" + UUID.randomUUID())
                .email("cat_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        TransactionCategory category = categoryRepository.save(TransactionCategory.builder()
                .name("Utilities")
                .user(user)
                .build());

        Principal simplePrincipal = user::getUsername;

        var fetched = service.get(category.getId(), simplePrincipal);
        assertEquals("Utilities", fetched.getName());

        assertDoesNotThrow(() -> service.delete(category.getId(), simplePrincipal));
    }

    @Test
    void testCreateAndUpdate_ForbiddenParentCategoryOwnedByOtherUser() {
        Role role = roleRepository.save(Role.builder().name("CAT_ROLE_" + UUID.randomUUID()).build());
        User owner = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("catowner_" + UUID.randomUUID())
                .email("owner_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());
        User other = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("catother_" + UUID.randomUUID())
                .email("other_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        TransactionCategory otherParent = categoryRepository.save(TransactionCategory.builder()
                .name("Other Parent")
                .user(other)
                .build());
        TransactionCategory ownCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Own Category")
                .user(owner)
                .build());

        Principal ownerPrincipal = owner::getUsername;

        ResponseStatusException createEx = assertThrows(ResponseStatusException.class, () ->
                service.create(CreateTransactionCategoryRequest.builder()
                        .name("Child")
                        .parentId(otherParent.getId())
                        .build(), ownerPrincipal)
        );
        assertEquals(403, createEx.getStatusCode().value());

        ResponseStatusException updateEx = assertThrows(ResponseStatusException.class, () ->
                service.update(ownCategory.getId(), UpdateTransactionCategoryRequest.builder()
                        .name("Own Category")
                        .parentId(otherParent.getId())
                        .build(), ownerPrincipal)
        );
        assertEquals(403, updateEx.getStatusCode().value());
    }
}
