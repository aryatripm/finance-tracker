import Foundation
import SwiftUI

enum TransactionFilter: String, CaseIterable, Identifiable {
    case all = "All"
    case income = "Income"
    case expense = "Expense"
    
    var id: String { rawValue }
    
    var iconName: String {
        switch self {
        case .all: return "line.3.horizontal.decrease.circle"
        case .income: return "arrow.down.left"
        case .expense: return "arrow.up.right"
        }
    }
}

enum DateRangePreset: String, CaseIterable, Identifiable {
    case allTime = "All Time"
    case thisMonth = "This Month"
    case last30Days = "Last 30 Days"
    case thisYear = "This Year"
    
    var id: String { rawValue }
}

@Observable
final class TransactionListViewModel {
    var overview: TransactionOverviewResponse?
    var transactions: [TransactionResponse] = []
    var categories: [TransactionCategoryResponse] = []
    
    var isLoading = false
    var isRefreshing = false
    var isLoadingNextPage = false
    var isFilterLoading = false
    var errorMessage: String?
    var totalItemsCount: Int? = nil
    
    private var filterTask: Task<Void, Never>?
    
    // Filters
    var selectedFilter: TransactionFilter = .all {
        didSet {
            guard selectedFilter != oldValue else { return }
            triggerFilterReload(debounce: false)
        }
    }
    var selectedCategoryId: Int? = nil {
        didSet {
            guard selectedCategoryId != oldValue else { return }
            triggerFilterReload(debounce: false)
        }
    }
    var startDateFilter: Date? = nil {
        didSet {
            guard startDateFilter != oldValue else { return }
            triggerFilterReload(debounce: false)
        }
    }
    var endDateFilter: Date? = nil {
        didSet {
            guard endDateFilter != oldValue else { return }
            triggerFilterReload(debounce: false)
        }
    }
    var activeDatePreset: DateRangePreset = .allTime
    var isShowingDateFilter: Bool = false
    var searchText: String = "" {
        didSet {
            guard searchText != oldValue else { return }
            triggerFilterReload(debounce: true)
        }
    }
    
    var currentPage = 0
    var hasMorePages = true
    
    var editingTransaction: TransactionResponse?
    var isShowingCreateSheet = false
    var transactionToDelete: TransactionResponse?
    var isShowingDeleteConfirmation = false
    
    private let transactionService: any TransactionServiceProtocol
    
    init(transactionService: any TransactionServiceProtocol = DependencyContainer.shared.transactionService) {
        self.transactionService = transactionService
    }
    
    // MARK: - Computed Filtered & Grouped Data
    
    var filteredTransactions: [TransactionResponse] {
        var result = transactions
        
        // 1. Income / Expense filter
        switch selectedFilter {
        case .all:
            break
        case .income:
            result = result.filter { $0.isIncome }
        case .expense:
            result = result.filter { $0.isExpense }
        }
        
        // 2. Category filter
        if let catId = selectedCategoryId {
            result = result.filter { $0.category?.id == catId }
        }
        
        // 3. Date Range filter (From & To)
        if let start = startDateFilter {
            let startDay = Calendar.current.startOfDay(for: start)
            result = result.filter { tx in
                guard let parsed = tx.parsedDate else { return false }
                return Calendar.current.startOfDay(for: parsed) >= startDay
            }
        }
        
        if let end = endDateFilter {
            let endDay = Calendar.current.startOfDay(for: end)
            result = result.filter { tx in
                guard let parsed = tx.parsedDate else { return false }
                return Calendar.current.startOfDay(for: parsed) <= endDay
            }
        }
        
        // 4. Search text filter
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if !trimmed.isEmpty {
            result = result.filter { tx in
                let descMatches = tx.description?.lowercased().contains(trimmed) == true
                let catMatches = tx.category?.name?.lowercased().contains(trimmed) == true
                return descMatches || catMatches
            }
        }
        
        return result
    }
    
    var groupedTransactions: [TransactionDateGroup] {
        let items = filteredTransactions
        let grouped = Dictionary(grouping: items) { $0.date ?? "No Date" }
        
        return grouped.map { (dateString, txs) in
            TransactionDateGroup(
                date: dateString,
                formattedDate: DateUtils.formatRelativeDisplay(dateString),
                transactions: txs
            )
        }.sorted { $0.date > $1.date }
    }
    
    var totalFilteredIncome: Decimal {
        filteredTransactions.filter { $0.isIncome }.reduce(Decimal.zero) { $0 + $1.amountDecimal }
    }
    
    var totalFilteredExpense: Decimal {
        filteredTransactions.filter { $0.isExpense }.reduce(Decimal.zero) { $0 + $1.amountDecimal }
    }
    
    var totalFilteredNet: Decimal {
        totalFilteredIncome - totalFilteredExpense
    }
    
    // MARK: - Filter Actions & State
    
    var isDateFilterActive: Bool {
        startDateFilter != nil || endDateFilter != nil
    }
    
    var isAnyFilterActive: Bool {
        selectedFilter != .all || selectedCategoryId != nil || isDateFilterActive || !searchText.isEmpty
    }
    
    var dateRangeSummaryText: String {
        if let start = startDateFilter, let end = endDateFilter {
            return "\(DateUtils.toDisplay(start)) – \(DateUtils.toDisplay(end))"
        } else if let start = startDateFilter {
            return "From \(DateUtils.toDisplay(start))"
        } else if let end = endDateFilter {
            return "Until \(DateUtils.toDisplay(end))"
        }
        return "All Dates"
    }
    
    func applyDatePreset(_ preset: DateRangePreset) {
        activeDatePreset = preset
        let calendar = Calendar.current
        let now = Date()
        
        switch preset {
        case .allTime:
            startDateFilter = nil
            endDateFilter = nil
        case .thisMonth:
            let comps = calendar.dateComponents([.year, .month], from: now)
            startDateFilter = calendar.date(from: comps)
            if let range = calendar.range(of: .day, in: .month, for: now),
               let start = startDateFilter {
                endDateFilter = calendar.date(byAdding: .day, value: range.count - 1, to: start)
            }
        case .last30Days:
            startDateFilter = calendar.date(byAdding: .day, value: -30, to: now)
            endDateFilter = now
        case .thisYear:
            let comps = calendar.dateComponents([.year], from: now)
            startDateFilter = calendar.date(from: comps)
            endDateFilter = now
        }
    }
    
    func clearDateFilter() {
        startDateFilter = nil
        endDateFilter = nil
        activeDatePreset = .allTime
    }
    
    func selectCategory(_ categoryId: Int?) {
        if selectedCategoryId == categoryId {
            selectedCategoryId = nil
        } else {
            selectedCategoryId = categoryId
        }
    }
    
    func resetAllFilters() {
        selectedFilter = .all
        selectedCategoryId = nil
        clearDateFilter()
        searchText = ""
    }
    
    // MARK: - Server-Side Filter Construction
    
    var serverFilterString: String {
        var parts: [String] = []
        
        // 1. Income / Expense filter
        switch selectedFilter {
        case .all:
            break
        case .income:
            parts.append("type eq INCOME")
        case .expense:
            parts.append("type eq EXPENSE")
        }
        
        // 2. Category filter
        if let catId = selectedCategoryId {
            parts.append("category.id eq \(catId)")
        }
        
        // 3. Date range filter (From & To)
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        dateFormatter.locale = Locale(identifier: "en_US_POSIX")
        
        if let start = startDateFilter {
            let startStr = dateFormatter.string(from: start)
            parts.append("date ge \(startStr)")
        }
        
        if let end = endDateFilter {
            let endStr = dateFormatter.string(from: end)
            parts.append("date le \(endStr)")
        }
        
        // 4. Search text filter (description)
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        if !trimmed.isEmpty {
            let sanitized = trimmed.replacingOccurrences(of: "\"", with: "")
            parts.append("description lk \"\(sanitized)\"")
        }
        
        return parts.joined(separator: " and ")
    }
    
    func triggerFilterReload(debounce: Bool = false) {
        filterTask?.cancel()
        filterTask = Task { @MainActor [weak self] in
            if debounce {
                try? await Task.sleep(nanoseconds: 350_000_000)
            } else {
                await Task.yield()
            }
            guard !Task.isCancelled else { return }
            await self?.fetchTransactions(page: 0, reset: true)
        }
    }
    
    func applyFilters() async {
        filterTask?.cancel()
        await fetchTransactions(page: 0, reset: true)
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        guard !isLoading else { return }
        isLoading = true
        errorMessage = nil
        
        async let overviewTask = fetchOverview()
        async let categoriesTask = fetchCategories()
        async let listTask = fetchTransactions(page: 0, reset: true)
        
        _ = await (overviewTask, categoriesTask, listTask)
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        async let overviewTask = fetchOverview()
        async let categoriesTask = fetchCategories()
        async let listTask = fetchTransactions(page: 0, reset: true)
        
        _ = await (overviewTask, categoriesTask, listTask)
        
        isRefreshing = false
    }
    
    func loadNextPageIfNeeded(currentItem: TransactionResponse) async {
        guard hasMorePages, !isLoadingNextPage, !isLoading, !isFilterLoading else { return }
        
        guard let last = filteredTransactions.last, last.id == currentItem.id else { return }
        
        isLoadingNextPage = true
        await fetchTransactions(page: currentPage + 1, reset: false)
        isLoadingNextPage = false
    }
    
    // MARK: - API Helpers
    
    private func fetchOverview() async {
        do {
            overview = try await transactionService.getOverview()
        } catch {
            // Tolerated
        }
    }
    
    private func fetchCategories() async {
        do {
            categories = try await transactionService.listCategories()
        } catch {
            // Tolerated
        }
    }
    
    private func fetchTransactions(page: Int, reset: Bool) async {
        do {
            if reset {
                isFilterLoading = true
            }
            let filter = serverFilterString
            let response = try await transactionService.listTransactions(
                page: page,
                size: 20,
                filter: filter,
                sort: "date desc"
            )
            let newItems = response.data ?? []
            
            if reset {
                transactions = newItems
            } else {
                transactions.append(contentsOf: newItems)
            }
            
            currentPage = page
            totalItemsCount = response.paging?.totalItem
            if let paging = response.paging, let totalPage = paging.totalPage {
                hasMorePages = (page + 1) < totalPage
            } else {
                hasMorePages = !newItems.isEmpty
            }
            isFilterLoading = false
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
            isFilterLoading = false
        } catch {
            errorMessage = error.localizedDescription
            isFilterLoading = false
        }
    }
    
    // MARK: - Delete Action
    
    func confirmDelete(transaction: TransactionResponse) {
        transactionToDelete = transaction
        isShowingDeleteConfirmation = true
    }
    
    func executeDelete() async {
        guard let item = transactionToDelete else { return }
        
        do {
            try await transactionService.deleteTransaction(id: item.id)
            transactions.removeAll { $0.id == item.id }
            if let count = totalItemsCount {
                totalItemsCount = max(0, count - 1)
            }
            transactionToDelete = nil
            await fetchOverview()
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
