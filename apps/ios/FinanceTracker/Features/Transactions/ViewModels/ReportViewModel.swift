import Foundation
import SwiftUI

// MARK: - Chart Group By Enum

enum ChartGroupBy: String, CaseIterable, Identifiable {
    case daily = "daily"
    case weekly = "weekly"
    case monthly = "monthly"
    
    var id: String { rawValue }
    
    var title: String {
        switch self {
        case .daily: return "Daily"
        case .weekly: return "Weekly"
        case .monthly: return "Monthly"
        }
    }
}

// MARK: - Category Pie Slice Model

struct CategoryPieSlice: Identifiable {
    let id: String
    let name: String
    let amount: Decimal
    let percentage: Double
    let color: Color
    let icon: String?
}

// MARK: - Daily Cash Flow Calendar Day Model

struct DailyCashFlowCalendarDay: Identifiable, Equatable {
    let id: String
    let day: Int
    let dateString: String
    let isCurrentMonth: Bool
    let income: Decimal
    let expense: Decimal
    let net: Decimal
    let hasActivity: Bool
}

// MARK: - Report View Model

@Observable
final class ReportViewModel {
    var selectedMonth: Int
    var selectedYear: Int
    
    var report: TransactionReportResponse?
    var chartItems: [TransactionChartResponse] = []
    var categoryBreakdown: [TransactionCount] = []
    var recurringOccurrences: [RecurringTransactionOccurrenceResponse] = []
    var recurringRules: [RecurringTransactionResponse] = []
    var recurringRulesMap: [Int: String] = [:]
    
    var selectedGroupBy: ChartGroupBy = .daily
    var selectedCalendarDay: DailyCashFlowCalendarDay?
    
    var isLoading = false
    var isRefreshing = false
    var isChartLoading = false
    var errorMessage: String?
    
    private let transactionService: any (TransactionReportServiceProtocol & RecurringTransactionServiceProtocol)
    
    init(
        transactionService: any (TransactionReportServiceProtocol & RecurringTransactionServiceProtocol) = DependencyContainer.shared.transactionService
    ) {
        self.transactionService = transactionService
        let calendar = Calendar.current
        let now = Date()
        self.selectedMonth = calendar.component(.month, from: now)
        self.selectedYear = calendar.component(.year, from: now)
    }
    
    // MARK: - Formatted Month Title
    
    var formattedPeriod: String {
        var components = DateComponents()
        components.month = selectedMonth
        components.year = selectedYear
        components.day = 1
        if let date = Calendar.current.date(from: components) {
            let formatter = DateFormatter()
            formatter.dateFormat = "MMMM yyyy"
            return formatter.string(from: date)
        }
        return "\(selectedMonth)/\(selectedYear)"
    }
    
    // MARK: - Navigation
    
    func previousMonth() async {
        if selectedMonth == 1 {
            selectedMonth = 12
            selectedYear -= 1
        } else {
            selectedMonth -= 1
        }
        selectedCalendarDay = nil
        await loadInitialData()
    }
    
    func nextMonth() async {
        if selectedMonth == 12 {
            selectedMonth = 1
            selectedYear += 1
        } else {
            selectedMonth += 1
        }
        selectedCalendarDay = nil
        await loadInitialData()
    }
    
    // MARK: - Computed Summary Figures
    
    var totalIncome: Decimal {
        report?.totalIncomeDecimal ?? 0
    }
    
    var totalExpense: Decimal {
        report?.totalExpenseDecimal ?? 0
    }
    
    var totalNet: Decimal {
        report?.totalDecimal ?? (totalIncome - totalExpense)
    }
    
    var savingsRate: Double {
        guard totalIncome > 0 else { return 0 }
        let netDouble = Double(truncating: totalNet as NSDecimalNumber)
        let incDouble = Double(truncating: totalIncome as NSDecimalNumber)
        return (netDouble / incDouble) * 100
    }
    
    var incomeGrowth: Double {
        report?.comparison?.incomeGrowthPercentage ?? 0
    }
    
    var expenseGrowth: Double {
        report?.comparison?.expenseGrowthPercentage ?? 0
    }
    
    var netGrowth: Double {
        report?.comparison?.netGrowthPercentage ?? 0
    }
    
    // MARK: - 1. Budget Usage
    
    var budgetCategories: [TransactionCategoryResponse] {
        report?.categories?.filter { $0.hasBudget } ?? []
    }
    
    var totalBudget: Decimal {
        budgetCategories.reduce(Decimal(0)) { $0 + $1.budgetDecimal }
    }
    
    var totalBudgetUsed: Decimal {
        budgetCategories.reduce(Decimal(0)) { $0 + $1.usedBudgetDecimal }
    }
    
    var totalBudgetRemaining: Decimal {
        max(0, totalBudget - totalBudgetUsed)
    }
    
    var totalBudgetUsageRatio: Double {
        guard totalBudget > 0 else { return 0 }
        return min(2.0, Double(truncating: (totalBudgetUsed / totalBudget) as NSDecimalNumber))
    }
    
    var totalBudgetUsagePercentage: Double {
        totalBudgetUsageRatio * 100.0
    }
    
    // MARK: - 2. Recurring Occurrences (Existing Only)
    
    var existingRecurringOccurrences: [RecurringTransactionOccurrenceResponse] {
        recurringOccurrences.filter { $0.isExists == true || $0.status?.uppercased() == "EXISTING" }
    }
    
    var totalRecurringAmount: Decimal {
        totalExistingRecurringAmount
    }
    
    var totalExistingRecurringAmount: Decimal {
        existingRecurringOccurrences.reduce(Decimal(0)) { sum, item in
            sum + CurrencyFormatter.parse(item.amount)
        }
    }
    
    func recurringName(for occ: RecurringTransactionOccurrenceResponse) -> String {
        if let id = occ.id, let name = recurringRulesMap[id], !name.isEmpty {
            return name
        }
        if let id = occ.id, let rt = recurringRules.first(where: { $0.id == id }), let name = rt.name, !name.isEmpty {
            return name
        }
        return occ.description ?? "Recurring Transaction"
    }
    
    // MARK: - 3. Trend Chart Totals
    
    var chartTotalIncome: Decimal {
        chartItems.reduce(Decimal(0)) { $0 + ($1.income ?? 0) }
    }
    
    var chartTotalExpense: Decimal {
        chartItems.reduce(Decimal(0)) { $0 + ($1.expense ?? 0) }
    }
    
    var chartTotalNet: Decimal {
        chartTotalIncome - chartTotalExpense
    }
    
    // MARK: - 4. Category Pie Slices
    
    var categorySlices: [CategoryPieSlice] {
        let colors: [Color] = [
            Color(red: 0.22, green: 0.55, blue: 0.98), // Blue
            Color(red: 0.65, green: 0.35, blue: 0.95), // Purple
            Color(red: 1.00, green: 0.55, blue: 0.20), // Orange
            Color(red: 0.98, green: 0.30, blue: 0.50), // Pink
            Color(red: 0.15, green: 0.78, blue: 0.70), // Teal
            Color(red: 0.35, green: 0.75, blue: 0.40), // Mint Green
            Color(red: 0.95, green: 0.75, blue: 0.20), // Yellow
            Color(red: 0.45, green: 0.55, blue: 0.75)  // Slate
        ]
        
        var items: [(name: String, amount: Decimal, icon: String?)] = []
        
        if let cats = report?.categories, !cats.isEmpty {
            for cat in cats {
                let amount = cat.usedBudgetDecimal
                if amount > 0 {
                    items.append((cat.name ?? "Category", amount, cat.icon))
                }
            }
        }
        
        if items.isEmpty {
            for count in categoryBreakdown {
                let amount = count.expense ?? 0
                if amount > 0 {
                    items.append((count.description ?? "Category", amount, nil))
                }
            }
        }
        
        items.sort { $0.amount > $1.amount }
        
        let total = items.reduce(Decimal(0)) { $0 + $1.amount }
        guard total > 0 else { return [] }
        
        var slices: [CategoryPieSlice] = []
        for (index, item) in items.enumerated() {
            let pct = Double(truncating: (item.amount / total) as NSDecimalNumber) * 100.0
            let color = colors[index % colors.count]
            slices.append(CategoryPieSlice(
                id: "\(item.name)-\(index)",
                name: item.name,
                amount: item.amount,
                percentage: pct,
                color: color,
                icon: item.icon
            ))
        }
        return slices
    }
    
    // MARK: - 5. Daily Cash Flow Calendar Days
    
    var calendarDays: [DailyCashFlowCalendarDay] {
        let calendar = Calendar.current
        var components = DateComponents()
        components.year = selectedYear
        components.month = selectedMonth
        components.day = 1
        
        guard let firstOfMonth = calendar.date(from: components),
              let dayRange = calendar.range(of: .day, in: .month, for: firstOfMonth) else {
            return []
        }
        
        // Monday as first day of week: Sunday (1) -> 6, Monday (2) -> 0, etc.
        let firstWeekday = calendar.component(.weekday, from: firstOfMonth)
        let leadingEmptyDays = (firstWeekday + 5) % 7
        
        var flowMap: [String: DailyCashFlowResponse] = [:]
        if let dailyItems = report?.dailyCashFlow {
            for item in dailyItems {
                if let date = item.date {
                    flowMap[date] = item
                }
            }
        }
        
        var days: [DailyCashFlowCalendarDay] = []
        
        // Leading days from previous month
        if leadingEmptyDays > 0 {
            if let prevMonth = calendar.date(byAdding: .month, value: -1, to: firstOfMonth),
               let prevRange = calendar.range(of: .day, in: .month, for: prevMonth) {
                let startDay = prevRange.count - leadingEmptyDays + 1
                for day in startDay...prevRange.count {
                    days.append(DailyCashFlowCalendarDay(
                        id: "prev-\(day)",
                        day: day,
                        dateString: "",
                        isCurrentMonth: false,
                        income: 0,
                        expense: 0,
                        net: 0,
                        hasActivity: false
                    ))
                }
            }
        }
        
        // Current month days
        for day in 1...dayRange.count {
            let dateString = String(format: "%04d-%02d-%02d", selectedYear, selectedMonth, day)
            let flow = flowMap[dateString]
            let inc = flow?.income ?? 0
            let exp = flow?.expense ?? 0
            let net = flow?.net ?? (inc - exp)
            let hasAct = inc > 0 || exp > 0
            
            days.append(DailyCashFlowCalendarDay(
                id: dateString,
                day: day,
                dateString: dateString,
                isCurrentMonth: true,
                income: inc,
                expense: exp,
                net: net,
                hasActivity: hasAct
            ))
        }
        
        // Trailing days to fill 7-column rows
        let remainder = days.count % 7
        if remainder > 0 {
            let trailingCount = 7 - remainder
            for day in 1...trailingCount {
                days.append(DailyCashFlowCalendarDay(
                    id: "next-\(day)",
                    day: day,
                    dateString: "",
                    isCurrentMonth: false,
                    income: 0,
                    expense: 0,
                    net: 0,
                    hasActivity: false
                ))
            }
        }
        
        return days
    }
    
    func selectCalendarDay(_ day: DailyCashFlowCalendarDay) {
        if day.isCurrentMonth {
            selectedCalendarDay = day
        }
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        isLoading = true
        errorMessage = nil
        
        await fetchAllData()
        
        // Default selected day: today if it has activity, or the latest active day in the month
        if selectedCalendarDay == nil {
            let days = calendarDays
            let todayString = DateUtils.toISO(Date())
            let todayDay = days.first(where: { $0.dateString == todayString })
            if let todayDay, todayDay.hasActivity {
                selectedCalendarDay = todayDay
            } else if let latestActiveDay = days.filter({ $0.isCurrentMonth && $0.hasActivity }).last {
                selectedCalendarDay = latestActiveDay
            } else {
                selectedCalendarDay = todayDay ?? days.first(where: { $0.isCurrentMonth })
            }
        }
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        await fetchAllData()
        
        isRefreshing = false
    }
    
    func setGroupBy(_ groupBy: ChartGroupBy) async {
        guard selectedGroupBy != groupBy else { return }
        selectedGroupBy = groupBy
        isChartLoading = true
        await fetchChart()
        isChartLoading = false
    }
    
    private func fetchAllData() async {
        async let reportTask: () = fetchReport()
        async let chartTask: () = fetchChart()
        async let categoriesTask: () = fetchCategoryBreakdown()
        async let recurringTask: () = fetchRecurringOccurrences()
        
        _ = await (reportTask, chartTask, categoriesTask, recurringTask)
    }
    
    private func fetchReport() async {
        do {
            report = try await transactionService.getReport(month: selectedMonth, year: selectedYear)
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
    
    func fetchChart() async {
        do {
            var monthsBack: Int? = nil
            if selectedGroupBy == .monthly {
                monthsBack = 6
            }
            chartItems = try await transactionService.getTransactionsChart(
                month: selectedMonth,
                year: selectedYear,
                groupBy: selectedGroupBy.rawValue,
                monthsBack: monthsBack,
                categoryIds: nil,
                filter: nil
            )
        } catch {
            chartItems = []
        }
    }
    
    private func fetchCategoryBreakdown() async {
        do {
            categoryBreakdown = try await transactionService.getCategoriesChart(filter: "")
        } catch {
            categoryBreakdown = []
        }
    }
    
    private func fetchRecurringOccurrences() async {
        let calendar = Calendar.current
        var startComponents = DateComponents()
        startComponents.year = selectedYear
        startComponents.month = selectedMonth
        startComponents.day = 1
        
        guard let startDate = calendar.date(from: startComponents),
              let range = calendar.range(of: .day, in: .month, for: startDate),
              let endDate = calendar.date(byAdding: .day, value: range.count - 1, to: startDate) else {
            return
        }
        
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let startStr = formatter.string(from: startDate)
        let endStr = formatter.string(from: endDate)
        
        do {
            recurringOccurrences = try await transactionService.getRecurringOccurrences(
                startDate: startStr,
                endDate: endStr
            )
        } catch {
            recurringOccurrences = []
        }
        
        // Populate recurring rules map for rule names
        if let rulesResp = try? await transactionService.listRecurringTransactions(page: 0, size: 100, filter: "", sort: "id asc") {
            recurringRules = rulesResp.data ?? []
            for rule in recurringRules {
                recurringRulesMap[rule.id] = rule.name
            }
        }
    }
}
