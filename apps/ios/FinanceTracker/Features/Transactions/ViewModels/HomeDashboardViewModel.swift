import Foundation
import SwiftUI

@Observable
final class HomeDashboardViewModel {
    var overview: TransactionOverviewResponse?
    var report: TransactionReportResponse?
    var categories: [TransactionCategoryResponse] = []
    var allTransactions: [TransactionResponse] = []
    
    var isLoading = false
    var isRefreshing = false
    var errorMessage: String?
    var onUnauthorized: (() -> Void)?
    
    // UI States
    var selectedCardIndex: Int = 0 // 0 = Today, 1 = This Month
    var isShowingNotificationSheet = false
    var isShowingCreateSheet = false
    var editingTransaction: TransactionResponse?
    
    private let transactionService: any TransactionServiceProtocol
    
    init(
        transactionService: any TransactionServiceProtocol = DependencyContainer.shared.transactionService,
        onUnauthorized: (() -> Void)? = nil
    ) {
        self.transactionService = transactionService
        self.onUnauthorized = onUnauthorized
    }
    
    // MARK: - Cash Flow Today
    
    var todayNetCashFlow: Decimal {
        overview?.totalTodayNetDecimal ?? 0
    }
    
    var todayIncome: Decimal {
        overview?.totalTodayIncomeDecimal ?? 0
    }
    
    var todayExpense: Decimal {
        overview?.totalTodayExpenseDecimal ?? 0
    }
    
    /// TODO add new endpoint
    var yesterdayComparisonPercentage: Double {
        return 0.0
    }
    
    var yesterdayComparisonString: String {
        let pct = yesterdayComparisonPercentage
        let sign = pct > 0 ? "+" : ""
        return "\(sign)\(String(format: "%.0f", pct))% from yesterday"
    }
    
    // MARK: - Cash Flow This Month
    
    var monthNetCashFlow: Decimal {
        report?.totalDecimal ?? 0
    }
    
    var monthIncome: Decimal {
        report?.totalIncomeDecimal ?? 0
    }
    
    var monthExpense: Decimal {
        report?.totalExpenseDecimal ?? 0
    }
    
    /// Perbandingan net cash flow bulan ini dengan bulan lalu
    var monthComparisonPercentage: Double {
        if let growth = report?.comparison?.netGrowthPercentage {
            return growth
        }
        return 0.0
    }
    
    var monthComparisonString: String {
        let pct = monthComparisonPercentage
        let sign = pct > 0 ? "+" : ""
        return "\(sign)\(String(format: "%.0f", pct))% from last month"
    }
    
    // MARK: - Upcoming Recurring Transactions
    
    var upcomingRecurringCount: Int = 0
    var upcomingRecurringAmount: Decimal = 0
    
    // MARK: - Budgets (Categories with Budget)
    
    var budgetCategories: [TransactionCategoryResponse] {
        // Ambil kategori dari report (yang memiliki data budget & usedBudget)
        let cats = report?.categories ?? []
        
        // Prioritaskan kategori yang memiliki budget > 0
        let budgeted = cats.filter { $0.hasBudget }
        if !budgeted.isEmpty {
            return budgeted
        }
        
        // Jika belum ada kategori dengan budget nominal, tampilkan kategori dengan usedBudget > 0
        let used = cats.filter { $0.usedBudgetDecimal > 0 }
        if !used.isEmpty {
            return used
        }
        
        return cats
    }
    
    // MARK: - Last Transactions (Grouped per section per day)
    
    var groupedRecentTransactions: [TransactionDateGroup] {
        // Gunakan recentTransactions dari overview jika ada, fallback ke allTransactions
        let sourceTransactions: [TransactionResponse]
        if let recent = overview?.recentTransactions, !recent.isEmpty {
            sourceTransactions = recent
        } else {
            sourceTransactions = Array()
        }
        
        let grouped = Dictionary(grouping: sourceTransactions) { $0.date ?? "" }
        
        return grouped.map { (dateString, txs) in
            TransactionDateGroup(
                date: dateString,
                formattedDate: DateUtils.formatRelativeDisplay(dateString),
                transactions: txs
            )
        }.sorted { $0.date > $1.date }
    }
    
    // MARK: - Uncategorized Transactions (Untuk Notification)
    
    var uncategorizedTransactions: [TransactionResponse] {
        allTransactions.filter { $0.category == nil || $0.category?.id == nil }
    }
    
    var uncategorizedCount: Int {
        uncategorizedTransactions.count
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        guard !isLoading else { return }
        isLoading = true
        errorMessage = nil
        
        await fetchAllData()
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        await fetchAllData()
        
        isRefreshing = false
    }
    
    private func fetchAllData() async {
        async let overviewTask: () = fetchOverview()
        async let reportTask: () = fetchReport()
        async let categoriesTask: () = fetchCategories()
        async let transactionsTask: () = fetchTransactions()
        async let recurringTask: () = fetchUpcomingRecurring()
        
        _ = await (overviewTask, reportTask, categoriesTask, transactionsTask, recurringTask)
    }
    
    private func fetchOverview() async {
        do {
            overview = try await transactionService.getOverview()
        } catch let error as NetworkError {
            handleError(error)
        } catch {
            handleGenericError(error)
        }
    }
    
    private func fetchReport() async {
        do {
            report = try await transactionService.getReport()
        } catch let error as NetworkError {
            handleError(error)
        } catch {
            handleGenericError(error)
        }
    }
    
    private func fetchCategories() async {
        do {
            categories = try await transactionService.listCategories()
        } catch let error as NetworkError {
            handleError(error)
        } catch {
            handleGenericError(error)
        }
    }
    
    private func fetchTransactions() async {
        do {
            let response = try await transactionService.listTransactions(page: 0, size: 50)
            allTransactions = response.data ?? []
        } catch let error as NetworkError {
            handleError(error)
        } catch {
            handleGenericError(error)
        }
    }
    
    private func fetchUpcomingRecurring() async {
        let calendar = Calendar.current
        let now = Date()
        guard let range = calendar.range(of: .day, in: .month, for: now),
              let startOfMonth = calendar.date(from: calendar.dateComponents([.year, .month], from: now)),
              let endOfMonth = calendar.date(byAdding: .day, value: range.count - 1, to: startOfMonth) else {
            return
        }
        let startStr = DateUtils.toISO(startOfMonth)
        let endStr = DateUtils.toISO(endOfMonth)
        
        do {
            let occurrences = try await transactionService.getRecurringOccurrences(startDate: startStr, endDate: endStr)
            let upcoming = occurrences.filter { $0.status == "UPCOMING" || $0.isExists == false }
            upcomingRecurringCount = upcoming.count
            upcomingRecurringAmount = upcoming.reduce(Decimal.zero) { sum, occ in
                sum + CurrencyFormatter.parse(occ.amount)
            }
        } catch {
            // Biarkan nilai default bila endpoint belum memiliki konfigurasi recurring
        }
    }
    
    private func handleError(_ error: NetworkError) {
        if case .unauthorized = error {
            onUnauthorized?()
        }
        if errorMessage == nil {
            errorMessage = error.errorDescription
        }
    }
    
    private func handleGenericError(_ error: Error) {
        if errorMessage == nil {
            errorMessage = error.localizedDescription
        }
    }
    
    // MARK: - Helper Growth Calculator
    
    private func calculateGrowth(current: Decimal, previous: Decimal) -> Double {
        if previous == 0 {
            if current == 0 { return 0.0 }
            return current > 0 ? 100.0 : -100.0
        }
        let diff = current - previous
        let ratio = diff / abs(previous)
        return Double(truncating: (ratio * 100) as NSDecimalNumber)
    }
}
