package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.TransactionIntegrationResponse;
import com.financetracker.features.transaction.model.UpdateTransactionIntegrationStatusRequest;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionIntegrationServiceUnitTest {

    @Mock
    private TransactionIntegrationRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QueryHelper<TransactionIntegration> queryHelper;

    @Mock
    private ValidationService validationService;

    @InjectMocks
    private TransactionIntegrationService service;

    private User owner;
    private User otherUser;
    private Principal ownerPrincipal;
    private Principal otherPrincipal;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(UUID.randomUUID()).username("owner").email("owner@example.com").build();
        otherUser = User.builder().id(UUID.randomUUID()).username("other").email("other@example.com").build();
        ownerPrincipal = () -> "owner";
        otherPrincipal = () -> "other";
    }

    @Test
    void list_buildsUserScopedSpecification() {
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(queryHelper.buildSort("id desc")).thenReturn(Sort.by(Sort.Direction.DESC, "id"));
        Specification<TransactionIntegration> baseSpec = (root, query, cb) -> cb.conjunction();
        when(queryHelper.buildSpecification("", "id desc")).thenReturn(baseSpec);

        TransactionIntegration entity = TransactionIntegration.builder()
                .id(1)
                .integrationName("BCA-EMAIL")
                .channel("EMAIL_FORWARD")
                .displayName("BCA Email Sync")
                .status("ACTIVE")
                .syncedCount(4)
                .integrationDate(LocalDateTime.now())
                .user(owner)
                .build();

        when(repository.findAll(ArgumentMatchers.<Specification<TransactionIntegration>>any(), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Specification<TransactionIntegration> usedSpec = invocation.getArgument(0);
                    assertNotSame(baseSpec, usedSpec, "Specification must be augmented with user ownership predicate");
                    return new PageImpl<>(List.of(entity));
                });

        Page<TransactionIntegrationResponse> result = service.list(0, 10, "", "id desc", ownerPrincipal);
        assertEquals(1, result.getTotalElements());
        assertEquals("BCA Email Sync", result.getContent().get(0).getDisplayName());
        assertEquals(4, result.getContent().get(0).getSyncedCount());
        assertEquals(owner.getId().toString(), result.getContent().get(0).getUserId());
    }

    @Test
    void list_unauthenticated_throwsUnauthorized() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.list(0, 10, "", "id desc", null)
        );
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void updateStatus_forbidsNonOwner_andClearsVerificationOnActive() {
        TransactionIntegration entity = TransactionIntegration.builder()
                .id(12)
                .integrationName("GMAIL-INTEGRATION")
                .status("MANUAL-VERIFYING")
                .verificationUrl("https://mail.google.com/mail/test")
                .lastErrorMessage("Needs manual click")
                .user(owner)
                .build();

        when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));
        when(repository.findById(12)).thenReturn(Optional.of(entity));

        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class, () ->
                service.updateStatus(12, new UpdateTransactionIntegrationStatusRequest("PAUSED"), otherPrincipal)
        );
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TransactionIntegrationResponse activated = service.updateStatus(
                12,
                new UpdateTransactionIntegrationStatusRequest("active"),
                ownerPrincipal
        );
        assertEquals("ACTIVE", activated.getStatus());
        assertNull(activated.getVerificationUrl());
        assertNull(activated.getLastErrorMessage());
    }

    @Test
    void updateStatus_rejectsUnsupportedStatus() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.updateStatus(1, new UpdateTransactionIntegrationStatusRequest("INVALID"), ownerPrincipal)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void delete_forbidsNonOwner_andDeletesForOwner() {
        TransactionIntegration entity = TransactionIntegration.builder()
                .id(20)
                .integrationName("WEBHOOK-SHORTCUT")
                .user(owner)
                .build();

        when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));
        when(repository.findById(20)).thenReturn(Optional.of(entity));

        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class, () ->
                service.delete(20, otherPrincipal)
        );
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        verify(repository, never()).delete(any(TransactionIntegration.class));

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        service.delete(20, ownerPrincipal);
        verify(repository).delete(entity);
    }
}
