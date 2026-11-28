package com.financetracker.features.transaction.service;

import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.repository.RecurringTransactionRepository;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionReportService {

    private final TransactionRepository transactionRepository;
    private final TransactionCategoryRepository transactionCategoryRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;
    private final QueryHelper<Transaction> queryHelperTransaction;

    private static final String[] INDONESIAN_MONTH_SHORT = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    public TransactionReportResponse get(Integer month, Integer year, Principal user) {
        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();

        LocalDate now = LocalDate.now();
        if (month == null) {
            month = now.getMonthValue();
        }
        if (year == null) {
            year = now.getYear();
        }

        LocalDate startOfMonth = LocalDate.of(year, month, 1);
        LocalDate endOfMonth = startOfMonth.plusMonths(1).minusDays(1);
        List<Transaction> transactions = transactionRepository.findByDateBetweenAndUser_Id(startOfMonth, endOfMonth, currentUser.getId());

        var totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var currentNetTotal = totalIncome.add(totalExpense.negate());

        // Previous month calculation
        LocalDate startOfPrevMonth = startOfMonth.minusMonths(1);
        LocalDate endOfPrevMonth = startOfMonth.minusDays(1);
        List<Transaction> prevTransactions = transactionRepository.findByDateBetweenAndUser_Id(
                startOfPrevMonth, endOfPrevMonth, currentUser.getId()
        );

        var prevTotalIncome = prevTransactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var prevTotalExpense = prevTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var prevNetTotal = prevTotalIncome.add(prevTotalExpense.negate());

        TransactionReportComparison comparison = TransactionReportComparison.builder()
                .incomeGrowthPercentage(calculateGrowthPercentage(totalIncome, prevTotalIncome))
                .expenseGrowthPercentage(calculateGrowthPercentage(totalExpense, prevTotalExpense))
                .netGrowthPercentage(calculateGrowthPercentage(currentNetTotal, prevNetTotal))
                .previousMonthIncome(prevTotalIncome.toPlainString())
                .previousMonthExpense(prevTotalExpense.toPlainString())
                .previousMonthTotal(prevNetTotal.toPlainString())
                .build();

        // Summary counts
        int totalTransactions = transactions.size();
        int incomeTransactions = (int) transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .count();
        int expenseTransactions = (int) transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .count();

        TransactionReportSummaryCount summaryCounts = TransactionReportSummaryCount.builder()
                .totalTransactions(totalTransactions)
                .incomeTransactions(incomeTransactions)
                .expenseTransactions(expenseTransactions)
                .build();

        // Averages
        int daysInMonth = startOfMonth.lengthOfMonth();
        BigDecimal dailyAverageExpense = daysInMonth > 0
                ? totalExpense.divide(BigDecimal.valueOf(daysInMonth), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal dailyAverageIncome = daysInMonth > 0
                ? totalIncome.divide(BigDecimal.valueOf(daysInMonth), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        TransactionReportAverage averages = TransactionReportAverage.builder()
                .dailyAverageExpense(dailyAverageExpense.toPlainString())
                .dailyAverageIncome(dailyAverageIncome.toPlainString())
                .build();

        List<TransactionCategory> categories = transactionCategoryRepository.findAll().stream()
                .filter(c -> c.getUser() != null && c.getUser().getId().equals(currentUser.getId()))
                .toList();

        BigDecimal totalBudget = categories.stream()
                .map(c -> c.getBudget() != null ? c.getBudget() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Integer, List<TransactionCategory>> categoryTree = new HashMap<>();
        for (TransactionCategory category : categories) {
            categoryTree.put(category.getId(), getChildrenCategories(category, categories));
        }

        var categoryResponses = categories.stream()
                .map(category -> toTransactionCategoryResponse(category, categoryTree, transactions, totalBudget))
                .toList();

        List<TransactionResponse> biggestTransactions = transactions.stream()
                .sorted((t1, t2) -> t2.getAmount().compareTo(t1.getAmount()))
                .limit(5)
                .map(this::toTransactionResponse)
                .toList();

        // Recurring transactions active in this month
        List<RecurringTransaction> allRecurring = recurringTransactionRepository.findAllByUser_Id(currentUser.getId());
        List<RecurringTransactionResponse> recurringResponses = new ArrayList<>();
        for (RecurringTransaction rt : allRecurring) {
            if (hasOccurrenceInMonth(rt, startOfMonth, endOfMonth)) {
                Transaction matchingTx = transactions.stream()
                        .filter(t -> t.getRecurringTransaction() != null && t.getRecurringTransaction().getId().equals(rt.getId()))
                        .findFirst()
                        .orElse(null);

                if (matchingTx == null) {
                    List<Transaction> pastTxs = transactionRepository.findByRecurringTransaction_IdOrderByDateAsc(rt.getId());
                    if (!pastTxs.isEmpty()) {
                        matchingTx = pastTxs.get(pastTxs.size() - 1);
                    }
                }

                String amount = matchingTx != null && matchingTx.getAmount() != null ? matchingTx.getAmount().toPlainString() : "0";
                String type = matchingTx != null && matchingTx.getType() != null ? matchingTx.getType().toString() : "EXPENSE";
                TransactionCategoryResponse catResp = null;
                if (matchingTx != null && matchingTx.getCategory() != null) {
                    catResp = TransactionCategoryResponse.builder()
                            .id(matchingTx.getCategory().getId())
                            .name(matchingTx.getCategory().getName())
                            .icon(matchingTx.getCategory().getIcon())
                            .build();
                }

                recurringResponses.add(RecurringTransactionResponse.builder()
                        .id(rt.getId())
                        .name(rt.getName())
                        .amount(amount)
                        .type(type)
                        .period(rt.getPeriod())
                        .frequency(rt.getFrequency())
                        .startDate(rt.getStartDate())
                        .category(catResp)
                        .build());
            }
        }

        // Daily cash flow aggregation for calendar
        Map<LocalDate, List<Transaction>> txByDate = transactions.stream()
                .filter(t -> t.getDate() != null)
                .collect(Collectors.groupingBy(Transaction::getDate));

        List<DailyCashFlowResponse> dailyCashFlow = new ArrayList<>();
        LocalDate curDay = startOfMonth;
        while (!curDay.isAfter(endOfMonth)) {
            List<Transaction> dayTxs = txByDate.getOrDefault(curDay, Collections.emptyList());
            BigDecimal dayIncome = dayTxs.stream()
                    .filter(t -> t.getType() == TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal dayExpense = dayTxs.stream()
                    .filter(t -> t.getType() == TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal dayNet = dayIncome.subtract(dayExpense);

            dailyCashFlow.add(DailyCashFlowResponse.builder()
                    .date(curDay.toString())
                    .income(dayIncome)
                    .expense(dayExpense)
                    .net(dayNet)
                    .build());

            curDay = curDay.plusDays(1);
        }

        List<String> daysOfWeek = new ArrayList<>();
        String dayOfMonth = startOfMonth.getDayOfMonth() + "-" + startOfMonth.lengthOfMonth();
        LocalDate weekCursor = startOfMonth;
        while (weekCursor.plusDays(7).getMonthValue() == month) {
            daysOfWeek.add(weekCursor.getDayOfMonth() + "-" + weekCursor.plusDays(6).getDayOfMonth());
            weekCursor = weekCursor.plusDays(7);
        }
        daysOfWeek.add(weekCursor.getDayOfMonth() + "-" + weekCursor.lengthOfMonth());

        return TransactionReportResponse.builder()
                .daysOfWeek(daysOfWeek)
                .daysOfMonth(dayOfMonth)
                .month(month)
                .year(year)
                .totalIncome(totalIncome.toPlainString())
                .totalExpense(totalExpense.toPlainString())
                .total(currentNetTotal.toPlainString())
                .categories(categoryResponses)
                .biggestTransaction(biggestTransactions)
                .biggestTransactions(biggestTransactions)
                .recurringTransactions(recurringResponses)
                .dailyCashFlow(dailyCashFlow)
                .comparison(comparison)
                .summaryCounts(summaryCounts)
                .averages(averages)
                .build();
    }

    private Double calculateGrowthPercentage(BigDecimal current, BigDecimal previous) {
        if (current == null) {
            current = BigDecimal.ZERO;
        }
        if (previous == null) {
            previous = BigDecimal.ZERO;
        }

        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            if (current.compareTo(BigDecimal.ZERO) == 0) {
                return 0.0;
            } else if (current.compareTo(BigDecimal.ZERO) > 0) {
                return 100.0;
            } else {
                return -100.0;
            }
        }

        BigDecimal diff = current.subtract(previous);
        return diff.multiply(BigDecimal.valueOf(100))
                .divide(previous.abs(), 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public List<TransactionCount> getTransactionsChart(String filter, Principal user) {
        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();
        List<Transaction> transactions;
        Specification<Transaction> spec = queryHelperTransaction.buildSpecification(filter, "date asc");
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), currentUser.getId())
        );

        try {
            transactions = transactionRepository.findAll(spec);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        Map<LocalDate, List<Transaction>> groupedTransactions = transactions.stream().collect(Collectors.groupingBy(Transaction::getDate));

        if (groupedTransactions.isEmpty()) {
            return Collections.emptyList();
        }

        SortedSet<LocalDate> keys = new TreeSet<>(groupedTransactions.keySet());
        LocalDate firstDate = LocalDate.parse(keys.first().getYear() + "-" + String.format("%02d", keys.first().getMonthValue()) + "-01");
        LocalDate lastDate = firstDate.plusMonths(1).minusDays(1);

        List<TransactionCount> result = new ArrayList<>();
        if (groupedTransactions.size() > 7) {
            // Weekly
            int i = 0;
            StringBuilder tempLabel = new StringBuilder();
            BigDecimal tempIncome = BigDecimal.ZERO;
            BigDecimal tempExpense = BigDecimal.ZERO;
            while (firstDate.isBefore(lastDate.plusDays(1))) {
                List<Transaction> data = groupedTransactions.get(firstDate);
                if (i == 0) {
                    tempLabel.append(firstDate.getDayOfMonth()).append(" - ");
                }
                if (data != null) {
                    tempIncome = tempIncome.add(data.stream().filter(t -> t.getType() == TransactionType.INCOME)
                            .map(Transaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                    tempExpense = tempExpense.add(data.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                            .map(Transaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                }
                i++;
                if (i >= 7 || firstDate.isEqual(lastDate)) {
                    tempLabel.append(firstDate.getDayOfMonth());
                    result.add(TransactionCount.builder().description(String.valueOf(tempLabel)).income(tempIncome).expense(tempExpense).build());
                    i = 0;
                    tempLabel = new StringBuilder();
                    tempIncome = BigDecimal.ZERO;
                    tempExpense = BigDecimal.ZERO;
                }
                firstDate = firstDate.plusDays(1);
            }
        } else {
            // Daily
            for (LocalDate entryKey : keys) {
                List<Transaction> data = groupedTransactions.get(entryKey);
                BigDecimal tempIncome = data.stream().filter(t -> t.getType() == TransactionType.INCOME)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal tempExpense = data.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.add(TransactionCount.builder().description(entryKey.toString()).income(tempIncome).expense(tempExpense).build());
            }
        }

        return result;
    }

    public List<TransactionChartResponse> getTransactionsChart(
            Integer month,
            Integer year,
            String groupBy,
            Integer monthsBack,
            List<Integer> categoryIds,
            String filter,
            Principal user
    ) {
        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();

        LocalDate now = LocalDate.now();
        if (month == null) {
            month = now.getMonthValue();
        }
        if (year == null) {
            year = now.getYear();
        }

        if (groupBy == null || groupBy.trim().isEmpty()) {
            groupBy = "daily";
        }
        groupBy = groupBy.trim().toLowerCase();

        LocalDate targetMonthStart = LocalDate.of(year, month, 1);
        LocalDate queryStartDate;
        LocalDate queryEndDate = targetMonthStart.plusMonths(1).minusDays(1);

        if ("monthly".equals(groupBy)) {
            int count = (monthsBack != null && monthsBack > 0) ? monthsBack : 6;
            queryStartDate = targetMonthStart.minusMonths(count - 1);
        } else {
            queryStartDate = targetMonthStart;
        }

        List<Transaction> transactions = transactionRepository.findByDateBetweenAndUser_Id(
                queryStartDate, queryEndDate, currentUser.getId()
        );

        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<TransactionCategory> userCategories = transactionCategoryRepository.findAll().stream()
                    .filter(c -> c.getUser() != null && c.getUser().getId().equals(currentUser.getId()))
                    .toList();
            Map<Integer, List<TransactionCategory>> categoryTree = new HashMap<>();
            for (TransactionCategory cat : userCategories) {
                categoryTree.put(cat.getId(), getChildrenCategories(cat, userCategories));
            }
            Set<Integer> allTargetCatIds = new HashSet<>();
            for (Integer catId : categoryIds) {
                if (catId != null) {
                    allTargetCatIds.add(catId);
                    collectCategoryIdsRecursive(catId, categoryTree, allTargetCatIds);
                }
            }
            transactions = transactions.stream()
                    .filter(t -> t.getCategory() != null && allTargetCatIds.contains(t.getCategory().getId()))
                    .toList();
        }

        List<TransactionChartResponse> result = new ArrayList<>();

        if ("monthly".equals(groupBy)) {
            int count = (monthsBack != null && monthsBack > 0) ? monthsBack : 6;
            for (int i = count - 1; i >= 0; i--) {
                LocalDate mStart = targetMonthStart.minusMonths(i);
                LocalDate mEnd = mStart.plusMonths(1).minusDays(1);

                List<Transaction> monthTxs = transactions.stream()
                        .filter(t -> t.getDate() != null && !t.getDate().isBefore(mStart) && !t.getDate().isAfter(mEnd))
                        .toList();

                BigDecimal income = monthTxs.stream()
                        .filter(t -> t.getType() == TransactionType.INCOME)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal expense = monthTxs.stream()
                        .filter(t -> t.getType() == TransactionType.EXPENSE)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal net = income.subtract(expense);

                String label = INDONESIAN_MONTH_SHORT[mStart.getMonthValue() - 1] + " " + mStart.getYear();

                result.add(TransactionChartResponse.builder()
                        .date(mStart.toString())
                        .label(label)
                        .income(income)
                        .expense(expense)
                        .net(net)
                        .build());
            }
        } else if ("weekly".equals(groupBy)) {
            int weekIndex = 1;
            LocalDate weekStart = targetMonthStart;
            LocalDate monthEnd = queryEndDate;

            while (!weekStart.isAfter(monthEnd)) {
                LocalDate weekEnd = weekStart.plusDays(6);
                if (weekEnd.isAfter(monthEnd)) {
                    weekEnd = monthEnd;
                }
                LocalDate finalWeekStart = weekStart;
                LocalDate finalWeekEnd = weekEnd;

                List<Transaction> weekTxs = transactions.stream()
                        .filter(t -> t.getDate() != null && !t.getDate().isBefore(finalWeekStart) && !t.getDate().isAfter(finalWeekEnd))
                        .toList();

                BigDecimal income = weekTxs.stream()
                        .filter(t -> t.getType() == TransactionType.INCOME)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal expense = weekTxs.stream()
                        .filter(t -> t.getType() == TransactionType.EXPENSE)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal net = income.subtract(expense);

                result.add(TransactionChartResponse.builder()
                        .date(finalWeekStart.toString())
                        .label("Minggu " + weekIndex)
                        .income(income)
                        .expense(expense)
                        .net(net)
                        .build());

                weekIndex++;
                weekStart = weekEnd.plusDays(1);
            }
        } else {
            // daily
            Map<LocalDate, List<Transaction>> txByDate = transactions.stream()
                    .filter(t -> t.getDate() != null)
                    .collect(Collectors.groupingBy(Transaction::getDate));

            LocalDate cur = targetMonthStart;
            LocalDate monthEnd = queryEndDate;

            while (!cur.isAfter(monthEnd)) {
                List<Transaction> dayTxs = txByDate.getOrDefault(cur, Collections.emptyList());
                BigDecimal income = dayTxs.stream()
                        .filter(t -> t.getType() == TransactionType.INCOME)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal expense = dayTxs.stream()
                        .filter(t -> t.getType() == TransactionType.EXPENSE)
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal net = income.subtract(expense);

                String label = String.format("%02d %s", cur.getDayOfMonth(), INDONESIAN_MONTH_SHORT[cur.getMonthValue() - 1]);

                result.add(TransactionChartResponse.builder()
                        .date(cur.toString())
                        .label(label)
                        .income(income)
                        .expense(expense)
                        .net(net)
                        .build());

                cur = cur.plusDays(1);
            }
        }

        return result;
    }

    public List<TransactionCount> getCategoriesChart(String filter, Principal user) {
        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();
        List<Transaction> transactions;
        Specification<Transaction> spec = queryHelperTransaction.buildSpecification(filter, "date asc");
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), currentUser.getId())
        );

        try {
            transactions = transactionRepository.findAll(spec);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        Map<TransactionCategory, List<Transaction>> groupedTransactions = transactions.stream().filter(t -> t.getCategory() != null).collect(Collectors.groupingBy(Transaction::getCategory));

        List<TransactionCount> result = new ArrayList<>();

        groupedTransactions.forEach((k, v) -> {
            BigDecimal tempIncome = v.stream().filter(t -> t.getType() == TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal tempExpense = v.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(TransactionCount.builder().description(k.getName()).income(tempIncome).expense(tempExpense).build());
        });

        result.sort((t1, t2) -> {
            BigDecimal e1 = t1.getExpense() != null ? t1.getExpense() : BigDecimal.ZERO;
            BigDecimal e2 = t2.getExpense() != null ? t2.getExpense() : BigDecimal.ZERO;
            int cmp = e2.compareTo(e1);
            if (cmp != 0) {
                return cmp;
            }
            BigDecimal i1 = t1.getIncome() != null ? t1.getIncome() : BigDecimal.ZERO;
            BigDecimal i2 = t2.getIncome() != null ? t2.getIncome() : BigDecimal.ZERO;
            cmp = i2.compareTo(i1);
            if (cmp != 0) {
                return cmp;
            }
            if (t1.getDescription() != null && t2.getDescription() != null) {
                return t1.getDescription().compareTo(t2.getDescription());
            }
            return 0;
        });

        if (result.size() > 5) {
            List<TransactionCount> top = result.subList(0, 4);
            List<TransactionCount> remaining = result.subList(4, result.size());

            BigDecimal otherIncome = remaining.stream()
                    .map(t -> t.getIncome() != null ? t.getIncome() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal otherExpense = remaining.stream()
                    .map(t -> t.getExpense() != null ? t.getExpense() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            TransactionCount others = TransactionCount.builder()
                    .description("Others")
                    .income(otherIncome)
                    .expense(otherExpense)
                    .build();

            List<TransactionCount> finalResult = new ArrayList<>(top);
            finalResult.add(others);
            return finalResult;
        }

        return result;
    }

    private boolean hasOccurrenceInMonth(RecurringTransaction rt, LocalDate startOfMonth, LocalDate endOfMonth) {
        if (rt.getStartDate() == null || rt.getStartDate().isAfter(endOfMonth)) {
            return false;
        }
        LocalDate cursor = rt.getStartDate();
        int frequency = rt.getFrequency() != null && rt.getFrequency() > 0 ? rt.getFrequency() : 1;
        RecurrencePeriod period = rt.getPeriod() != null ? rt.getPeriod() : RecurrencePeriod.MONTHLY;

        while (cursor.isBefore(startOfMonth)) {
            LocalDate next = advanceDate(cursor, period, frequency);
            if (!next.isAfter(cursor)) {
                break;
            }
            cursor = next;
        }

        return !cursor.isBefore(startOfMonth) && !cursor.isAfter(endOfMonth);
    }

    private LocalDate advanceDate(LocalDate date, RecurrencePeriod period, int frequency) {
        return switch (period) {
            case DAILY -> date.plusDays(frequency);
            case WEEKLY -> date.plusWeeks(frequency);
            case MONTHLY -> date.plusMonths(frequency);
            case YEARLY -> date.plusYears(frequency);
        };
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
                .build();
    }

    private TransactionCategoryResponse toTransactionCategoryResponse(TransactionCategory transactionCategory,
                                                                      Map<Integer, List<TransactionCategory>> categoryTree,
                                                                      List<Transaction> transactions,
                                                                      BigDecimal totalBudget) {
        Set<Integer> categoryIds = collectCategoryIds(transactionCategory, categoryTree);
        BigDecimal usedBudget = transactions.stream()
                .filter(transaction -> transaction.getCategory() != null && categoryIds.contains(transaction.getCategory().getId()))
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Double allocationPercentage = 0.0;
        if (transactionCategory.getBudget() != null && totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            allocationPercentage = transactionCategory.getBudget()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalBudget, 2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return TransactionCategoryResponse.builder()
                .id(transactionCategory.getId())
                .name(transactionCategory.getName())
                .icon(transactionCategory.getIcon())
                .budget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().toPlainString() : null)
                .usedBudget(usedBudget.toPlainString())
                .remainingBudget(transactionCategory.getBudget() != null ? transactionCategory.getBudget().subtract(usedBudget).toPlainString() : null)
                .allocationPercentage(allocationPercentage)
                .build();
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
