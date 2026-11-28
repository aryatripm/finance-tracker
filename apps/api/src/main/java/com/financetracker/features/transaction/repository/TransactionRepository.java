package com.financetracker.features.transaction.repository;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, Integer>, JpaSpecificationExecutor<Transaction> {
    Page<Transaction> findAllByUserId(Pageable pageable, UUID userId);

    List<Transaction> findAllByUserId(PageRequest pageRequest, UUID userId);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId "
            + "AND (:categoryId IS NULL OR t.category.id = :categoryId) "
            + "AND (:type IS NULL OR t.type = :type)"
            + "AND (:fromDate IS NULL OR t.date >= :fromDate) "
            + "AND (:toDate IS NULL OR t.date <= :toDate) "
            + "AND (:search IS NULL OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND (:minAmount IS NULL OR t.amount >= :minAmount) "
            + "AND (:maxAmount IS NULL OR t.amount <= :maxAmount) "
    )
    Page<Transaction> findTransactions(
            Pageable pageable,
            @Param("userId") UUID userId,
            @Param("type") String type,
            @Param("categoryId") Integer categoryId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("search") String search,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount
    );

    Integer countByDateAndUser_Id(@NonNull LocalDate date, @NonNull UUID id);

    List<Transaction> findByDateAndUser_Id(PageRequest pageRequest, @NonNull LocalDate date, @NonNull UUID id);

    List<Transaction> findByDateAndUser_Id(@NonNull LocalDate date, @NonNull UUID id);

    @Query(value = """
             SELECT\s
                 TO_CHAR(date, 'DD Mon YYYY') AS description,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'EXPENSE'), 0) AS totalExpense,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'INCOME'), 0) AS totalIncome
             FROM\s
                 transactions
             WHERE\s
                 user_id = :userId
                 AND date >= CURRENT_DATE - INTERVAL '7 days' AND date <= CURRENT_DATE
                 AND is_deleted = false
             GROUP BY\s
                 date
             ORDER BY\s
                 date DESC
            \s""", nativeQuery = true)
    List<TransactionCount> getLastSevenDaysTransactionCount(@Param("userId") UUID userId);

    @Query(value = """
             SELECT\s
                 TO_CHAR(DATE_TRUNC('week', date), 'DD Mon YYYY') || ' - ' ||\s
                 TO_CHAR(DATE_TRUNC('week', date) + INTERVAL '6 days', 'DD Mon YYYY') AS description,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'EXPENSE'), 0) AS expense,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'INCOME'), 0) AS income
             FROM\s
                 transactions
             WHERE\s
                 user_id = :userId
                 AND date >= CURRENT_DATE - INTERVAL '4 weeks' AND date <= CURRENT_DATE
                 AND is_deleted = false
             GROUP BY\s
                 DATE_TRUNC('year', date), DATE_TRUNC('month', date), DATE_TRUNC('week', date)
             ORDER BY\s
                 DATE_TRUNC('year', date) DESC, DATE_TRUNC('month', date) DESC, DATE_TRUNC('week', date) DESC
            \s""", nativeQuery = true)
    List<TransactionCount> getLastFourWeeksTransactionCount(@Param("userId") UUID userId);

    @Query(value = """
             SELECT\s
                 TO_CHAR(DATE_TRUNC('month', date), 'Mon YYYY') AS description,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'EXPENSE'), 0) AS totalExpense,
                 COALESCE(SUM(amount) FILTER (WHERE type = 'INCOME'), 0) AS totalIncome
             FROM\s
                 transactions
             WHERE\s
                 user_id = :userId
                 AND date >= CURRENT_DATE - INTERVAL '12 months' AND date <= CURRENT_DATE
                 AND is_deleted = false
             GROUP BY\s
                 DATE_TRUNC('year', date), DATE_TRUNC('month', date)
             ORDER BY\s
                 DATE_TRUNC('year', date) DESC, DATE_TRUNC('month', date) DESC
            \s""", nativeQuery = true)
    List<TransactionCount> getLastTwelveMonthTransactionCount(@Param("userId") UUID userId);

    List<Transaction> findAllByDateAndAmountAndUser_Id(@NonNull LocalDate date, @NonNull BigDecimal amount, @NonNull UUID id);

    List<Transaction> findByDateBetweenAndUser_Id(@NonNull LocalDate dateStart, @NonNull LocalDate dateEnd, @NonNull UUID id);

    List<Transaction> findByRecurringTransaction_IdOrderByDateAsc(@NonNull Integer id);

    // Find transactions by a list of ids that belong to a specific user (used for bulk operations)
    List<Transaction> findAllByIdInAndUser_Id(@NonNull List<Integer> ids, @NonNull UUID userId);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category WHERE t.user.id = :userId AND t.category IS NOT NULL AND LOWER(TRIM(t.description)) = LOWER(TRIM(:description)) ORDER BY t.date DESC, t.id DESC")
    List<Transaction> findFirstByUserIdAndDescriptionExact(
            @Param("userId") UUID userId,
            @Param("description") String description,
            Pageable pageable
    );

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category WHERE t.user.id = :userId AND t.category IS NOT NULL ORDER BY t.date DESC, t.id DESC")
    List<Transaction> findRecentCategorizedTransactions(
            @Param("userId") UUID userId,
            Pageable pageable
    );
}
