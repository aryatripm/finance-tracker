import Foundation
import SwiftUI

struct NextPaymentInfo {
    let date: Date?
    let formattedDate: String
    let countdownText: String
    let isUrgent: Bool
}

@Observable
final class RecurringTransactionsViewModel {
    var occurrences: [RecurringTransactionOccurrenceResponse] = []
    var rules: [RecurringTransactionResponse] = []
    
    var currentRulesPage = 0
    var hasMoreRulesPages = true
    var isLoadingNextRulesPage = false
    var totalRulesCount: Int? = nil
    
    var isLoading = false
    var isRefreshing = false
    var errorMessage: String?
    
    // UI State
    var selectedTab: Int = 0 // 0 = Subscriptions (List), 1 = Calendar
    var isShowingCreateSheet = false
    var ruleToDelete: RecurringTransactionResponse?
    var isShowingDeleteConfirmation = false
    
    // Calendar State
    var currentCalendarMonth: Date = {
        let calendar = Calendar.current
        let comps = calendar.dateComponents([.year, .month], from: Date())
        return calendar.date(from: comps) ?? Date()
    }()
    var selectedCalendarDate: Date = Calendar.current.startOfDay(for: Date())
    
    private let transactionService: any RecurringTransactionServiceProtocol
    
    init(transactionService: any RecurringTransactionServiceProtocol = DependencyContainer.shared.transactionService) {
        self.transactionService = transactionService
    }
    
    // MARK: - Computed Properties
    
    var upcomingOccurrences: [RecurringTransactionOccurrenceResponse] {
        occurrences.filter { $0.status == "UPCOMING" || $0.isExists == false }
    }
    
    var totalUpcomingCount: Int {
        upcomingOccurrences.count
    }
    
    var totalUpcomingAmount: Decimal {
        upcomingOccurrences.reduce(Decimal.zero) { sum, item in
            sum + CurrencyFormatter.parse(item.amount)
        }
    }
    
    // MARK: - Next Payment Helper for Rules
    
    func nextPaymentInfo(for rule: RecurringTransactionResponse) -> NextPaymentInfo {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())
        
        // 1. Try to find a matching upcoming occurrence in the future
        if let matched = occurrences.first(where: { occ in
            guard let occDateStr = occ.date, let occDate = DateUtils.parseISO(occDateStr) else { return false }
            let isSameRule = (occ.description == rule.name) ||
                             (rule.category != nil && occ.category?.id == rule.category?.id)
            return isSameRule && calendar.startOfDay(for: occDate) >= today
        }), let occDateStr = matched.date, let occDate = DateUtils.parseISO(occDateStr) {
            let startOfOcc = calendar.startOfDay(for: occDate)
            let diffDays = calendar.dateComponents([.day], from: today, to: startOfOcc).day ?? 0
            let countdown = formatCountdown(diffDays: diffDays)
            return NextPaymentInfo(
                date: occDate,
                formattedDate: DateUtils.formatDisplay(occDateStr),
                countdownText: countdown,
                isUrgent: diffDays >= 0 && diffDays <= 3
            )
        }
        
        // 2. Project from startDate + period + frequency
        guard let startStr = rule.startDate,
              let startDate = DateUtils.parseISO(startStr) else {
            return NextPaymentInfo(date: nil, formattedDate: "-", countdownText: "Schedule not set", isUrgent: false)
        }
        
        let freq = max(1, rule.frequency ?? 1)
        let period = (rule.period ?? "MONTHLY").uppercased()
        
        var nextDate = calendar.startOfDay(for: startDate)
        var iterations = 0
        projectionLoop: while nextDate < today && iterations < 500 {
            iterations += 1
            let prevDate = nextDate
            switch period {
            case "DAILY":
                guard let advanced = calendar.date(byAdding: .day, value: freq, to: nextDate) else { break projectionLoop }
                nextDate = advanced
            case "WEEKLY":
                guard let advanced = calendar.date(byAdding: .weekOfYear, value: freq, to: nextDate) else { break projectionLoop }
                nextDate = advanced
            case "YEARLY":
                guard let advanced = calendar.date(byAdding: .year, value: freq, to: nextDate) else { break projectionLoop }
                nextDate = advanced
            case "MONTHLY":
                fallthrough
            default:
                guard let advanced = calendar.date(byAdding: .month, value: freq, to: nextDate) else { break projectionLoop }
                nextDate = advanced
            }
            if nextDate <= prevDate {
                break projectionLoop
            }
        }
        
        let diffDays = calendar.dateComponents([.day], from: today, to: nextDate).day ?? 0
        let dateString = DateUtils.toISO(nextDate)
        let countdown = formatCountdown(diffDays: diffDays)
        
        return NextPaymentInfo(
            date: nextDate,
            formattedDate: DateUtils.formatDisplay(dateString),
            countdownText: countdown,
            isUrgent: diffDays >= 0 && diffDays <= 3
        )
    }
    
    private func formatCountdown(diffDays: Int) -> String {
        if diffDays == 0 {
            return "Today"
        } else if diffDays == 1 {
            return "Tomorrow"
        } else if diffDays > 1 {
            return "In \(diffDays) days"
        } else {
            return "\(abs(diffDays)) days ago"
        }
    }
    
    // MARK: - Calendar Helpers
    
    var calendarMonthTitle: String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US")
        formatter.dateFormat = "MMMM yyyy"
        return formatter.string(from: currentCalendarMonth)
    }
    
    func changeMonth(by value: Int) {
        let calendar = Calendar.current
        guard let newMonth = calendar.date(byAdding: .month, value: value, to: currentCalendarMonth) else { return }
        currentCalendarMonth = newMonth
        Task {
            await fetchOccurrences(for: currentCalendarMonth)
        }
    }
    
    func calendarDays() -> [Date?] {
        let calendar = Calendar.current
        guard let range = calendar.range(of: .day, in: .month, for: currentCalendarMonth),
              let firstDayOfMonth = calendar.date(from: calendar.dateComponents([.year, .month], from: currentCalendarMonth)) else {
            return []
        }
        
        // 1 = Sunday, 2 = Monday, ...
        let firstWeekday = calendar.component(.weekday, from: firstDayOfMonth)
        // Adjust for Monday start (0 = Mon, ..., 6 = Sun)
        let leadPadding = (firstWeekday + 5) % 7
        
        var days: [Date?] = Array(repeating: nil, count: leadPadding)
        for day in 1...range.count {
            if let date = calendar.date(byAdding: .day, value: day - 1, to: firstDayOfMonth) {
                days.append(date)
            }
        }
        return days
    }
    
    func occurrencesForDate(_ date: Date) -> [RecurringTransactionOccurrenceResponse] {
        let calendar = Calendar.current
        let targetDay = calendar.startOfDay(for: date)
        
        return occurrences.filter { occ in
            guard let dateStr = occ.date, let d = DateUtils.parseISO(dateStr) else { return false }
            return calendar.isDate(d, inSameDayAs: targetDay)
        }
    }
    
    func hasOccurrences(on date: Date) -> Bool {
        !occurrencesForDate(date).isEmpty
    }
    
    var occurrencesForSelectedDate: [RecurringTransactionOccurrenceResponse] {
        occurrencesForDate(selectedCalendarDate)
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        guard !isLoading else { return }
        isLoading = true
        errorMessage = nil
        
        await fetchData()
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        await fetchData()
        
        isRefreshing = false
    }
    
    private func fetchData() async {
        await fetchOccurrences(for: currentCalendarMonth)
        await fetchRules()
    }
    
    private func fetchOccurrences(for monthDate: Date = Date()) async {
        let calendar = Calendar.current
        guard let range = calendar.range(of: .day, in: .month, for: monthDate),
              let startOfMonth = calendar.date(from: calendar.dateComponents([.year, .month], from: monthDate)),
              let endOfMonth = calendar.date(byAdding: .day, value: range.count - 1, to: startOfMonth) else {
            return
        }
        let startStr = DateUtils.toISO(startOfMonth)
        let endStr = DateUtils.toISO(endOfMonth)
        
        do {
            occurrences = try await transactionService.getRecurringOccurrences(startDate: startStr, endDate: endStr)
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
    
    func loadNextRulesPageIfNeeded(currentRule: RecurringTransactionResponse) async {
        guard hasMoreRulesPages, !isLoadingNextRulesPage, !isLoading else { return }
        guard let last = rules.last, last.id == currentRule.id else { return }
        
        isLoadingNextRulesPage = true
        await fetchRules(page: currentRulesPage + 1, reset: false)
        isLoadingNextRulesPage = false
    }
    
    private func fetchRules(page: Int = 0, reset: Bool = true) async {
        do {
            let response = try await transactionService.listRecurringTransactions(page: page, size: 20, filter: "", sort: "id desc")
            let newItems = response.data ?? []
            if reset {
                rules = newItems
            } else {
                rules.append(contentsOf: newItems)
            }
            currentRulesPage = page
            totalRulesCount = response.paging?.totalItem
            if let paging = response.paging, let totalPage = paging.totalPage {
                hasMoreRulesPages = (page + 1) < totalPage
            } else {
                hasMoreRulesPages = !newItems.isEmpty
            }
        } catch let error as NetworkError {
            if errorMessage == nil { errorMessage = error.errorDescription }
        } catch {
            if errorMessage == nil { errorMessage = error.localizedDescription }
        }
    }
    
    // MARK: - Actions
    
    func confirmDelete(rule: RecurringTransactionResponse) {
        ruleToDelete = rule
        isShowingDeleteConfirmation = true
    }
    
    func executeDelete() async {
        guard let rule = ruleToDelete else { return }
        do {
            try await transactionService.deleteRecurringTransaction(id: rule.id)
            rules.removeAll { $0.id == rule.id }
            if let count = totalRulesCount {
                totalRulesCount = max(0, count - 1)
            }
            ruleToDelete = nil
            await fetchOccurrences(for: currentCalendarMonth)
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
