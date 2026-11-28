package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.repository.RecurringTransactionRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.financetracker.features.transaction.model.RecurrencePeriod.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecurringTransactionService {

    private final ValidationService validationService;
    private final RecurringTransactionRepository recurringTransactionRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final QueryHelper<RecurringTransaction> queryHelper;

    @Audited(entityName = "RECURRING_TRANSACTION", action = AuditAction.CREATE)
    public RecurringTransactionResponse create(CreateRecurringTransactionRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        RecurringTransaction rt = RecurringTransaction.builder()
                .name(request.getName())
                .period(request.getPeriod())
                .frequency(request.getFrequency())
                .startDate(request.getStartDate())
                .user(user)
                .build();

        recurringTransactionRepository.save(rt);

        return toRecurringTransactionResponse(rt);
    }

    public Page<RecurringTransactionResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<RecurringTransaction> recurringTransactions;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<RecurringTransaction> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            recurringTransactions = recurringTransactionRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<RecurringTransactionResponse> transactionResponses = recurringTransactions.getContent().stream()
                .map(this::toRecurringTransactionResponse)
                .toList();
        return new PageImpl<>(transactionResponses, pageable, recurringTransactions.getTotalElements());
    }

    public RecurringTransactionResponse get(Integer id, Principal principal) {
        RecurringTransaction rt = recurringTransactionRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Recurring transaction not found")
        );

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        if (!rt.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this recurring transaction");
        }

        return toRecurringTransactionResponse(rt);
    }

    @Transactional
    @Audited(entityName = "RECURRING_TRANSACTION", action = AuditAction.UPDATE)
    public RecurringTransactionResponse update(Integer id, UpdateRecurringTransactionRequest request, Principal principal) {
        validationService.validate(request);
        RecurringTransaction rt = recurringTransactionRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Recurring transaction not found")
        );

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        if (!rt.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this recurring transaction");
        }

        if (request.getName() != null) rt.setName(request.getName());
        if (request.getPeriod() != null) rt.setPeriod(request.getPeriod());
        if (request.getFrequency() != null) rt.setFrequency(request.getFrequency());
        if (request.getStartDate() != null) rt.setStartDate(request.getStartDate());

        recurringTransactionRepository.save(rt);

        return toRecurringTransactionResponse(rt);
    }

    @Audited(entityName = "RECURRING_TRANSACTION", action = AuditAction.DELETE)
    public void delete(Integer id, Principal principal) {
        RecurringTransaction rt = recurringTransactionRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Recurring transaction not found")
        );

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        if (!rt.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this recurring transaction");
        }

        recurringTransactionRepository.delete(rt);
    }

    /**
     * Preview occurrences from a recurring transaction without saving to database.
     * Shows existing transactions and upcoming occurrences based on period and frequency.
     * Supported periods: DAILY, WEEKLY, MONTHLY, YEARLY.
     *
     * @param startDate Start date for generating occurrences (inclusive)
     * @param endDate End date for generating occurrences (inclusive)
     * @param principal Current user principal
     * @return List of occurrences with status (EXISTING or UPCOMING)
     */
    public List<RecurringTransactionOccurrenceResponse> generateOccurrences(LocalDate startDate, LocalDate endDate, Principal principal) {
        var currentUser = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        List<RecurringTransactionOccurrenceResponse> occurrences = new ArrayList<>();

        List<RecurringTransaction> recurringTransactions = recurringTransactionRepository.findAllByUser_Id(currentUser.getId());

        for (var rt : recurringTransactions) {
            // Fetch existing transactions for this recurring transaction (efficient single query)
            List<Transaction> existedTransactions = transactionRepository.findByRecurringTransaction_IdOrderByDateAsc(rt.getId());

            // Convert to map for O(1) lookup instead of O(n) list search
            Map<LocalDate, Transaction> existingMap = new HashMap<>();
            for (Transaction t : existedTransactions) {
                existingMap.put(t.getDate(), t);
            }

            LocalDate cursor = calculateNextOccurrence(rt.getStartDate(), startDate, rt.getPeriod(), rt.getFrequency());

            while (cursor.isBefore(endDate) || cursor.equals(endDate)) {
                LocalDate currentDate = cursor;
                Transaction existingTransaction = existingMap.get(currentDate);

                if (existingTransaction != null) {
                    // Transaction already exists
                    occurrences.add(
                            RecurringTransactionOccurrenceResponse.builder()
                                    .id(rt.getId())
                                    .transactionId(existingTransaction.getId())
                                    .date(existingTransaction.getDate().toString())
                                    .description(existingTransaction.getDescription())
                                    .amount(existingTransaction.getAmount() == null ? "0" : existingTransaction.getAmount().toPlainString())
                                    .type(existingTransaction.getType() == null ? null : existingTransaction.getType().toString())
                                    .category(existingTransaction.getCategory() != null ?
                                            TransactionCategoryResponse.builder()
                                                    .id(existingTransaction.getCategory().getId())
                                                    .name(existingTransaction.getCategory().getName())
                                                    .build() : null)
                                    .isExists(true)
                                    .status("EXISTING")
                                    .build()
                    );
                    // Remove from map so we don't process it again later
                    existingMap.remove(currentDate);
                } else {
                    // Upcoming transaction (not yet created)
                    occurrences.add(
                            RecurringTransactionOccurrenceResponse.builder()
                                    .id(rt.getId())
                                    .transactionId(null)
                                    .date(currentDate.toString())
                                    .description(rt.getName())
                                    .amount("0")
                                    .type(null)
                                    .category(null)
                                    .isExists(false)
                                    .status("UPCOMING")
                                    .build()
                    );
                }

                // Advance cursor based on period enum
                cursor = switch (rt.getPeriod()) {
                    case DAILY -> cursor.plusDays(rt.getFrequency());
                    case WEEKLY -> cursor.plusWeeks(rt.getFrequency());
                    case MONTHLY -> cursor.plusMonths(rt.getFrequency());
                    case YEARLY -> cursor.plusYears(rt.getFrequency());
                };
            }

            // Add remaining transactions that don't match recurring dates but fall within range
            for (Transaction remainingTransaction : existingMap.values()) {
                if ((remainingTransaction.getDate().isAfter(startDate) || remainingTransaction.getDate().equals(startDate)) &&
                    (remainingTransaction.getDate().isBefore(endDate) || remainingTransaction.getDate().equals(endDate))) {
                    occurrences.add(
                            RecurringTransactionOccurrenceResponse.builder()
                                    .id(rt.getId())
                                    .transactionId(remainingTransaction.getId())
                                    .date(remainingTransaction.getDate().toString())
                                    .description(remainingTransaction.getDescription())
                                    .amount(remainingTransaction.getAmount() == null ? "0" : remainingTransaction.getAmount().toPlainString())
                                    .type(remainingTransaction.getType() == null ? null : remainingTransaction.getType().toString())
                                    .category(remainingTransaction.getCategory() != null ?
                                            TransactionCategoryResponse.builder()
                                                    .id(remainingTransaction.getCategory().getId())
                                                    .name(remainingTransaction.getCategory().getName())
                                                    .build() : null)
                                    .isExists(true)
                                    .status("EXISTING")
                                    .build()
                    );
                }
            }
        }

        return occurrences;
    }

    /**
     * Calculate the next occurrence date from the recurring start date.
     * If referenceDate is before or on startDate, returns startDate.
     * Otherwise, calculates the next occurrence based on period and frequency.
     */
    private LocalDate calculateNextOccurrence(LocalDate startDate, LocalDate referenceDate, RecurrencePeriod period, Integer frequency) {
        if (!referenceDate.isAfter(startDate)) {
            return startDate;
        }

        LocalDate cursor = startDate;
        while (cursor.isBefore(referenceDate)) {
            cursor = switch (period) {
                case DAILY -> cursor.plusDays(frequency);
                case WEEKLY -> cursor.plusWeeks(frequency);
                case MONTHLY -> cursor.plusMonths(frequency);
                case YEARLY -> cursor.plusYears(frequency);
            };
        }

        return cursor;
    }

    private RecurringTransactionResponse toRecurringTransactionResponse(RecurringTransaction rt) {
        return RecurringTransactionResponse.builder()
                .id(rt.getId())
                .name(rt.getName())
                .period(rt.getPeriod())
                .frequency(rt.getFrequency())
                .startDate(rt.getStartDate())
                .build();
    }
}
