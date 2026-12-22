package com.financetracker.features.transaction.service;

import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.parser.BankStatementParserService;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import com.financetracker.features.transaction.repository.RecurringTransactionRepository;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.CreateTransactionWebhookRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final ValidationService validationService;
    private final TransactionRepository transactionRepository;
    private final TransactionCategoryRepository transactionCategoryRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;
    private final UserRepository userRepository;
    private final QueryHelper<Transaction> queryHelper;
    private final BankStatementParserService bankStatementParserService;
    private final TransactionCategoryMatchingService transactionCategoryMatchingService;
    private final TransactionIntegrationService transactionIntegrationService;
    private final TransactionIntegrationLogService transactionIntegrationLogService;

    private TransactionCategory resolveOwnedCategory(Integer categoryId, User user) {
        if (categoryId == null || categoryId <= 0) {
            return null;
        }
        TransactionCategory category = transactionCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Category not found"));
        if (category.getUser() != null && !category.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to use this category");
        }
        return category;
    }

    private RecurringTransaction resolveOwnedRecurring(Integer recurringId, User user) {
        if (recurringId == null || recurringId <= 0) {
            return null;
        }
        RecurringTransaction recurring = recurringTransactionRepository.findById(recurringId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Recurring Transaction not found"));
        if (recurring.getUser() != null && !recurring.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to use this recurring transaction");
        }
        return recurring;
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.CREATE)
    public TransactionResponse create(CreateTransactionRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        TransactionCategory category = resolveOwnedCategory(request.getCategoryId(), user);
        if (category == null) {
            category = transactionCategoryMatchingService.findMatchingCategory(user, request.getDescription()).orElse(null);
        }

        RecurringTransaction recurring = resolveOwnedRecurring(request.getRecurringId(), user);

        try {
            TransactionType.valueOf(request.getType());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid transaction type");
        }

        var transaction = Transaction.builder()
                .amount(new BigDecimal(request.getAmount()))
                .description(request.getDescription())
                .date(request.getDate())
                .type(TransactionType.valueOf(request.getType()))
                .category(category)
                .recurringTransaction(recurring)
                .user(user)
                .build();

        transactionRepository.save(transaction);

        return toTransactionResponse(transaction);
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.CREATE)
    public List<TransactionResponse> createBulk(CreateBulkTransactionRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        List<Transaction> transactions = new ArrayList<>();

        request.getTransactions().forEach(createTransactionRequest -> {
            TransactionCategory category = resolveOwnedCategory(createTransactionRequest.getCategoryId(), user);

            try {
                TransactionType.valueOf(createTransactionRequest.getType());
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid transaction type");
            }

            var transaction = Transaction.builder()
                    .amount(new BigDecimal(createTransactionRequest.getAmount()))
                    .description(createTransactionRequest.getDescription())
                    .date(createTransactionRequest.getDate())
                    .type(TransactionType.valueOf(createTransactionRequest.getType()))
                    .category(category)
                    .user(user)
                    .build();

            transactions.add(transaction);
        });

        transactionRepository.saveAll(transactions);

        return transactions.stream()
                .map(this::toTransactionResponse)
                .toList();
    }

    public TransactionResponse get(Integer id, Principal user) {
        var transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction not found"));

        String username = user.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!transaction.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this category");
        }

        return toTransactionResponse(transaction);
    }

    public TransactionOverviewResponse getOverview(Principal user) {
        String username = user.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate currentMonthStart = today.withDayOfMonth(1);
        LocalDate currentMonthEnd = currentMonthStart.plusMonths(1).minusDays(1);

        var totalTodayTransactions = transactionRepository.countByDateAndUser_Id(today, currentUser.getId());
        var totalTodayTransaction = transactionRepository.findByDateAndUser_Id(today, currentUser.getId());
        var totalTodayIncome = totalTodayTransaction.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalTodayExpense = totalTodayTransaction.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var yesterdayTransactionList = transactionRepository.findByDateAndUser_Id(yesterday, currentUser.getId());
        var yesterdayTransactions = yesterdayTransactionList.size();
        var yesterdayIncome = yesterdayTransactionList.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var yesterdayExpense = yesterdayTransactionList.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var todayBigTransactions = totalTodayTransaction.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .sorted((t1, t2) -> t2.getAmount().compareTo(t1.getAmount()))
                .limit(5)
                .map(this::toTransactionResponse)
                .toList();

        Map<TransactionCategory, List<Transaction>> groupedTransactions = totalTodayTransaction.stream()
                .filter(t -> t.getCategory() != null)
                .collect(Collectors.groupingBy(Transaction::getCategory));
        List<TransactionCount> todayBigTransactionCategories = new ArrayList<>();
        groupedTransactions.forEach((k, v) -> {
            BigDecimal tempIncome = v.stream().filter(t -> t.getType() == TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal tempExpense = v.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            todayBigTransactionCategories.add(TransactionCount.builder().description(k.getName()).income(tempIncome).expense(tempExpense).build());
        });

        var recentTransactions = transactionRepository.findByDateAndUser_Id(PageRequest.of(0, 5, Sort.by("date").descending()), LocalDate.now(), currentUser.getId())
                .stream()
                .map(this::toTransactionResponse)
                .toList();

        List<TransactionCategory> categories = transactionCategoryRepository.findAll().stream()
                .filter(c -> c.getUser() != null && c.getUser().getId().equals(currentUser.getId()))
                .toList();

        List<Transaction> monthTransactions = transactionRepository.findByDateBetweenAndUser_Id(currentMonthStart, currentMonthEnd, currentUser.getId());
        Map<Integer, List<TransactionCategory>> categoryTree = new HashMap<>();
        for (TransactionCategory category : categories) {
            categoryTree.put(category.getId(), getChildrenCategories(category, categories));
        }

        List<TransactionCategoryResponse> categoryResponses = categories.stream()
                .map(category -> toBudgetCategoryResponse(category, categoryTree, monthTransactions))
                .toList();

        return TransactionOverviewResponse.builder()
                .totalTodayTransactions(totalTodayTransactions)
                .totalTodayExpense(totalTodayExpense.toPlainString())
                .totalTodayIncome(totalTodayIncome.toPlainString())
                .yesterdayTransactions(yesterdayTransactions)
                .yesterdayIncome(yesterdayIncome.toPlainString())
                .yesterdayExpense(yesterdayExpense.toPlainString())
                .lastSevenDaysTransactionCount(transactionRepository.getLastSevenDaysTransactionCount(currentUser.getId()))
                .lastFourWeeksTransactionCount(transactionRepository.getLastFourWeeksTransactionCount(currentUser.getId()))
                .lastTwelveMonthsTransactionCount(transactionRepository.getLastTwelveMonthTransactionCount(currentUser.getId()))
                .todayBigTransactions(todayBigTransactions)
                .todayBigTransactionCategories(todayBigTransactionCategories)
                .recentTransactions(recentTransactions)
                .categories(categoryResponses)
                .build();
    }

    public Page<TransactionResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<Transaction> transactions;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<Transaction> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            transactions = transactionRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<TransactionResponse> transactionResponses = transactions.getContent().stream()
                .map(this::toTransactionResponse)
                .toList();
        return new PageImpl<>(transactionResponses, pageable, transactions.getTotalElements());
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.UPDATE)
    @Transactional
    public TransactionResponse update(Integer id, UpdateTransactionRequest request, Principal user) {
        validationService.validate(request);

        var transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction not found"));

        String username = user.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!transaction.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this transaction");
        }

        if (request.getAmount() != null) {
            transaction.setAmount(new BigDecimal(request.getAmount()));
        }
        if (request.getDescription() != null) {
            transaction.setDescription(request.getDescription());
        }
        if (request.getDate() != null) {
            transaction.setDate(request.getDate());
        }
        if (request.getType() != null) {
            try {
                transaction.setType(TransactionType.valueOf(request.getType()));
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid transaction type");
            }
        }
        transaction.setCategory(resolveOwnedCategory(request.getCategoryId(), currentUser));
        transaction.setRecurringTransaction(resolveOwnedRecurring(request.getRecurringId(), currentUser));

        transactionRepository.save(transaction);

        return toTransactionResponse(transaction);
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.DELETE)
    public void delete(Integer id, Principal user) {
        var transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Transaction not found"));

        String username = user.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!transaction.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this transaction");
        }

        transactionRepository.delete(transaction);
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.UPDATE)
    @Transactional
    public List<TransactionResponse> bulkUpdateCategory(BulkUpdateTransactionCategoryRequest request, Principal principal) {
        validationService.validate(request);

        var currentUser = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        // If category is provided, ensure it exists and belongs to the user (or is global if applicable)
        TransactionCategory category = resolveOwnedCategory(request.getCategoryId(), currentUser);

        List<Transaction> transactions = transactionRepository.findAllByIdInAndUser_Id(request.getTransactionIds(), currentUser.getId());

        if (transactions.size() != request.getTransactionIds().size()) {
            throw new ResponseStatusException(NOT_FOUND, "Some transactions not found or not owned by current user");
        }

        for (Transaction t : transactions) {
            t.setCategory(category);
        }

        transactionRepository.saveAll(transactions);

        log.info("Bulk update category performed by user {} for transactions: {}", currentUser.getId(), request.getTransactionIds());

        return transactions.stream().map(this::toTransactionResponse).toList();
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.CREATE)
    public List<ImportTransactionResponse> importTransactions(MultipartFile[] files, Principal principal) {
        if (files == null || files.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No files uploaded");
        }

        String username = principal.getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        List<ImportTransactionResponse> responses = new ArrayList<>();
        var matcher = transactionCategoryMatchingService.createBatchMatcher(currentUser);

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;

            try (InputStream in = file.getInputStream()) {
                if (file.getOriginalFilename() != null && file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                    List<ParsedTransaction> parsedTransactions = bankStatementParserService.parsePdf(in);
                    responses.addAll(mapToImportResponses(parsedTransactions, currentUser, matcher));
                }
            } catch (ResponseStatusException e) {
                throw e;
            } catch (Exception e) {
                log.error("Error importTransactions: {}", e.getMessage(), e);
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to process file: " + file.getOriginalFilename());
            }
        }

        return responses;
    }

    private List<ImportTransactionResponse> mapToImportResponses(
            List<ParsedTransaction> parsedTransactions,
            User currentUser,
            TransactionCategoryMatchingService.BatchMatcher matcher
    ) {
        return parsedTransactions.stream().map(pt -> {
            LocalDate date = LocalDate.parse(pt.getDate(), DateTimeFormatter.ISO_DATE);
            BigDecimal amount = new BigDecimal(pt.getAmount());

            List<Transaction> duplicateCheck = transactionRepository.findAllByDateAndAmountAndUser_Id(
                    date,
                    amount,
                    currentUser.getId()
            );

            boolean isDuplicate = !duplicateCheck.isEmpty();

            TransactionCategory matchedCategory = matcher.match(pt.getDescription()).orElse(null);
            if (matchedCategory == null && isDuplicate && duplicateCheck.get(0).getCategory() != null) {
                matchedCategory = duplicateCheck.get(0).getCategory();
            }

            TransactionCategoryResponse categoryResponse = matchedCategory != null ? TransactionCategoryResponse.builder()
                    .id(matchedCategory.getId())
                    .name(matchedCategory.getName())
                    .icon(matchedCategory.getIcon())
                    .build() : null;

            return ImportTransactionResponse.builder()
                    .transaction(TransactionResponse.builder()
                            .date(pt.getDate())
                            .description(pt.getDescription())
                            .amount(pt.getAmount())
                            .type(pt.getType())
                            .category(categoryResponse)
                            .build())
                    .isDuplicate(isDuplicate)
                    .existingTransaction(isDuplicate ? toTransactionResponse(duplicateCheck.get(0)) : null)
                    .build();
        }).toList();
    }

    @com.financetracker.features.audit.aspect.Audited(entityName = "TRANSACTION", action = com.financetracker.features.audit.model.AuditAction.CREATE)
    public WebhookResponse createTransactionFromEmail(CreateTransactionWebhookRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        String sourceLabel = (request.getSource() != null && !request.getSource().isBlank())
                ? request.getSource().trim()
                : "Webhook / iOS Shortcut";
        String integrationName = "WEBHOOK-SHORTCUT";

        if (transactionIntegrationService.isIntegrationPaused(user, integrationName)) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sourceLabel,
                    "Skipped webhook transaction (" + request.getDescription() + ") while integration is paused.",
                    "SKIPPED",
                    integrationName,
                    "WEBHOOK_SHORTCUT",
                    null
            );
            return WebhookResponse.builder()
                    .status("SKIPPED")
                    .message("Webhook integration is currently paused.")
                    .build();
        }

        BigDecimal parsedAmount;
        try {
            parsedAmount = new BigDecimal(request.getAmount().trim());
            if (parsedAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }
        } catch (Exception e) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sourceLabel,
                    "Invalid webhook amount '" + request.getAmount() + "' for '" + request.getDescription() + "'",
                    "FAILED",
                    integrationName,
                    "WEBHOOK_SHORTCUT",
                    null
            );
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid amount: must be a positive number");
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(request.getDate().trim());
        } catch (Exception e) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sourceLabel,
                    "Invalid webhook date '" + request.getDate() + "' (expected yyyy-MM-dd)",
                    "FAILED",
                    integrationName,
                    "WEBHOOK_SHORTCUT",
                    null
            );
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date format. Expected yyyy-MM-dd");
        }

        TransactionType txType = TransactionType.EXPENSE;
        if (request.getType() != null && !request.getType().isBlank()) {
            try {
                txType = TransactionType.valueOf(request.getType().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                transactionIntegrationLogService.recordLog(
                        user,
                        sourceLabel,
                        "Invalid transaction type '" + request.getType() + "' (expected EXPENSE or INCOME)",
                        "FAILED",
                        integrationName,
                        "WEBHOOK_SHORTCUT",
                        null
                );
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid transaction type. Expected EXPENSE or INCOME");
            }
        }

        var category = transactionCategoryMatchingService.findMatchingCategory(user, request.getDescription()).orElse(null);

        var transaction = Transaction.builder()
                .amount(parsedAmount)
                .description(request.getDescription().trim())
                .date(parsedDate)
                .type(txType)
                .category(category)
                .user(user)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        transactionIntegrationService.upsertIntegration(
                user,
                integrationName,
                "WEBHOOK_SHORTCUT",
                "iOS Shortcut & Webhook",
                "ACTIVE",
                null,
                null,
                true
        );
        transactionIntegrationLogService.recordLog(
                user,
                sourceLabel,
                "Recorded " + txType.name() + " transaction: " + savedTransaction.getDescription()
                        + " (" + savedTransaction.getAmount().toPlainString() + ")"
                        + (category != null ? " [Category: " + category.getName() + "]" : ""),
                "SUCCESS",
                integrationName,
                "WEBHOOK_SHORTCUT",
                savedTransaction.getId()
        );

        return WebhookResponse.builder()
                .message(savedTransaction.getDescription() + "|" + savedTransaction.getAmount().toPlainString() + "|" + savedTransaction.getDate().toString())
                .status("Transaction created successfully")
                .build();
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount().toPlainString())
                .description(transaction.getDescription())
                .date(transaction.getDate().toString())
                .type(transaction.getType().toString())
                .category(
                        transaction.getCategory() != null ? TransactionCategoryResponse.builder()
                                .id(transaction.getCategory().getId())
                                .name(transaction.getCategory().getName())
                                .icon(transaction.getCategory().getIcon())
                                .build() : null
                )
                .recurring(
                        transaction.getRecurringTransaction() != null ? RecurringTransactionResponse.builder()
                                .id(transaction.getRecurringTransaction().getId())
                                .name(transaction.getRecurringTransaction().getName())
                                .period(transaction.getRecurringTransaction().getPeriod())
                                .frequency(transaction.getRecurringTransaction().getFrequency())
                                .startDate(transaction.getRecurringTransaction().getStartDate())
                                .build() : null
                )
                .build();
    }

    private TransactionCategoryResponse toTransactionCategoryResponse(TransactionCategory transactionCategory) {
        TransactionCategoryResponse response = TransactionCategoryResponse.builder()
                .id(transactionCategory.getId())
                .name(transactionCategory.getName())
                .user(
                        UserResponse.builder()
                                .id(transactionCategory.getUser().getId().toString())
                                .username(transactionCategory.getUser().getUsername())
                                .email(transactionCategory.getUser().getEmail())
                                .role(RoleResponse.builder().id(transactionCategory.getUser().getRole().getId()).name(transactionCategory.getUser().getRole().getName()).build())
                                .build()
                )
                .budget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().toPlainString() : null)
                .usedBudget(BigDecimal.ZERO.toPlainString())
                .remainingBudget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().toPlainString() : null)
                .build();
        if (transactionCategory.getParent() != null) {
            response.setParent(
                    TransactionCategoryResponse.builder()
                            .id(transactionCategory.getParent().getId())
                            .name(transactionCategory.getParent().getName())
                            .budget(transactionCategory.getParent().getBudget() != null ? transactionCategory.getParent().getBudget().toPlainString() : null)
                            .usedBudget(BigDecimal.ZERO.toPlainString())
                            .remainingBudget(transactionCategory.getParent().getBudget() != null ? transactionCategory.getParent().getBudget().toPlainString() : null)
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
                                    .budget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                                    .usedBudget(BigDecimal.ZERO.toPlainString())
                                    .remainingBudget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                                    .build())
                            .toList());
        }
        return response;
    }

    private TransactionCategoryResponse toBudgetCategoryResponse(TransactionCategory category,
                                                                Map<Integer, List<TransactionCategory>> categoryTree,
                                                                List<Transaction> monthTransactions) {
        Set<Integer> categoryIds = collectCategoryIds(category, categoryTree);
        BigDecimal usedBudget = monthTransactions.stream()
                .filter(transaction -> transaction.getCategory() != null && categoryIds.contains(transaction.getCategory().getId()))
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        TransactionCategoryResponse response = TransactionCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .budget(category.getBudget() != null ? category.getBudget().toPlainString() : null)
                .usedBudget(usedBudget.toPlainString())
                .remainingBudget(category.getBudget() != null ? category.getBudget().subtract(usedBudget).toPlainString() : null)
                .build();

        if (category.getParent() != null) {
            response.setParent(TransactionCategoryResponse.builder()
                    .id(category.getParent().getId())
                    .name(category.getParent().getName())
                    .budget(category.getParent().getBudget() != null ? category.getParent().getBudget().toPlainString() : null)
                    .usedBudget(BigDecimal.ZERO.toPlainString())
                    .remainingBudget(category.getParent().getBudget() != null ? category.getParent().getBudget().toPlainString() : null)
                    .build());
        }

        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            response.setChildren(category.getChildren().stream()
                    .map(child -> TransactionCategoryResponse.builder()
                            .id(child.getId())
                            .name(child.getName())
                            .budget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                            .usedBudget(BigDecimal.ZERO.toPlainString())
                            .remainingBudget(child.getBudget() != null ? child.getBudget().toPlainString() : null)
                            .build())
                    .toList());
        }

        return response;
    }

    private Set<Integer> collectCategoryIds(TransactionCategory category, Map<Integer, List<TransactionCategory>> categoryTree) {
        Set<Integer> ids = new HashSet<>();
        collectCategoryIdsRecursive(category.getId(), categoryTree, ids);
        return ids;
    }

    private void collectCategoryIdsRecursive(Integer categoryId, Map<Integer, List<TransactionCategory>> categoryTree, Set<Integer> ids) {
        if (categoryId == null || ids.contains(categoryId)) {
            return;
        }
        ids.add(categoryId);
        for (TransactionCategory child : categoryTree.getOrDefault(categoryId, List.of())) {
            collectCategoryIdsRecursive(child.getId(), categoryTree, ids);
        }
    }

    private List<TransactionCategory> getChildrenCategories(TransactionCategory category, List<TransactionCategory> categories) {
        return categories.stream()
                .filter(candidate -> category.getId().equals(candidate.getParent() != null ? candidate.getParent().getId() : null))
                .toList();
    }
}
