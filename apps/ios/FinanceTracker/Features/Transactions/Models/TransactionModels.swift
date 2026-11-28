import Foundation

// MARK: - Transaction
struct TransactionResponse: Decodable, Identifiable {
    let id: Int
    let description: String?
    let amount: String?
    let type: String?        // "INCOME" | "EXPENSE"
    let date: String?        // "2026-11-06" (LocalDate)
    let category: TransactionCategoryResponse?
    let recurring: RecurringTransactionResponse?
    let user: UserResponse?
    
    var amountDecimal: Decimal { CurrencyFormatter.parse(amount) }
    var isIncome: Bool { type?.uppercased() == "INCOME" }
    var isExpense: Bool { type?.uppercased() == "EXPENSE" }
    var parsedDate: Date? { DateUtils.parse(date) }
    var displayAmount: String {
        let prefix = isIncome ? "+ " : "- "
        return "\(prefix)\(CurrencyFormatter.formatIDR(amountDecimal))"
    }
    
    init(
        id: Int,
        description: String? = nil,
        amount: String? = nil,
        type: String? = nil,
        date: String? = nil,
        category: TransactionCategoryResponse? = nil,
        recurring: RecurringTransactionResponse? = nil,
        user: UserResponse? = nil
    ) {
        self.id = id
        self.description = description
        self.amount = amount
        self.type = type
        self.date = date
        self.category = category
        self.recurring = recurring
        self.user = user
    }
}

// MARK: - Transaction Category (Class to support recursive parent/children)
final class TransactionCategoryResponse: Decodable, Identifiable {
    let id: Int
    let name: String?
    let icon: String?
    let parent: TransactionCategoryResponse?
    let children: [TransactionCategoryResponse]?
    let budget: String?
    let usedBudget: String?
    let remainingBudget: String?
    let allocationPercentage: Double?
    
    var budgetDecimal: Decimal { CurrencyFormatter.parse(budget) }
    var usedBudgetDecimal: Decimal { CurrencyFormatter.parse(usedBudget) }
    var remainingBudgetDecimal: Decimal {
        if let remainingBudget, !remainingBudget.isEmpty {
            return CurrencyFormatter.parse(remainingBudget)
        }
        return max(0, budgetDecimal - usedBudgetDecimal)
    }
    var hasBudget: Bool { budget != nil && budgetDecimal > 0 }
    var budgetUsageRatio: Double {
        if budgetDecimal > 0 {
            return Double(truncating: (usedBudgetDecimal / budgetDecimal) as NSDecimalNumber)
        }
        if let allocationPercentage {
            return allocationPercentage / 100.0
        }
        return 0.0
    }
    var budgetUsagePercentage: Double { budgetUsageRatio * 100.0 }
    
    init(
        id: Int,
        name: String? = nil,
        icon: String? = nil,
        parent: TransactionCategoryResponse? = nil,
        children: [TransactionCategoryResponse]? = nil,
        budget: String? = nil,
        usedBudget: String? = nil,
        remainingBudget: String? = nil,
        allocationPercentage: Double? = nil
    ) {
        self.id = id
        self.name = name
        self.icon = icon
        self.parent = parent
        self.children = children
        self.budget = budget
        self.usedBudget = usedBudget
        self.remainingBudget = remainingBudget
        self.allocationPercentage = allocationPercentage
    }
}

// MARK: - Recurring Transaction
struct RecurringTransactionResponse: Decodable, Identifiable {
    let id: Int
    let name: String?
    let period: String?     // "DAILY" | "WEEKLY" | "MONTHLY" | "YEARLY"
    let frequency: Int?
    let startDate: String?
    let amount: String?
    let type: String?
    let category: TransactionCategoryResponse?
}

// MARK: - Transaction Overview (Dashboard)
struct TransactionOverviewResponse: Decodable {
    let totalTodayTransactions: Int?
    let totalTodayIncome: String?
    let totalTodayExpense: String?
    let lastSevenDaysTransactionCount: [TransactionCount]?
    let lastFourWeeksTransactionCount: [TransactionCount]?
    let lastTwelveMonthsTransactionCount: [TransactionCount]?
    let todayBigTransactions: [TransactionResponse]?
    let todayBigTransactionCategories: [TransactionCount]?
    let recentTransactions: [TransactionResponse]?
    let categories: [TransactionCategoryResponse]?
    
    var totalTodayIncomeDecimal: Decimal { CurrencyFormatter.parse(totalTodayIncome) }
    var totalTodayExpenseDecimal: Decimal { CurrencyFormatter.parse(totalTodayExpense) }
    var totalTodayNetDecimal: Decimal { totalTodayIncomeDecimal - totalTodayExpenseDecimal }
    
    init(
        totalTodayTransactions: Int? = nil,
        totalTodayIncome: String? = nil,
        totalTodayExpense: String? = nil,
        lastSevenDaysTransactionCount: [TransactionCount]? = nil,
        lastFourWeeksTransactionCount: [TransactionCount]? = nil,
        lastTwelveMonthsTransactionCount: [TransactionCount]? = nil,
        todayBigTransactions: [TransactionResponse]? = nil,
        todayBigTransactionCategories: [TransactionCount]? = nil,
        recentTransactions: [TransactionResponse]? = nil,
        categories: [TransactionCategoryResponse]? = nil
    ) {
        self.totalTodayTransactions = totalTodayTransactions
        self.totalTodayIncome = totalTodayIncome
        self.totalTodayExpense = totalTodayExpense
        self.lastSevenDaysTransactionCount = lastSevenDaysTransactionCount
        self.lastFourWeeksTransactionCount = lastFourWeeksTransactionCount
        self.lastTwelveMonthsTransactionCount = lastTwelveMonthsTransactionCount
        self.todayBigTransactions = todayBigTransactions
        self.todayBigTransactionCategories = todayBigTransactionCategories
        self.recentTransactions = recentTransactions
        self.categories = categories
    }
}

struct TransactionCount: Decodable, Identifiable {
    var id: String { description ?? UUID().uuidString }
    let description: String?
    let expense: Decimal?
    let income: Decimal?
    
    init(description: String? = nil, expense: Decimal? = nil, income: Decimal? = nil) {
        self.description = description
        self.expense = expense
        self.income = income
    }
}

// MARK: - Transaction Report
struct TransactionReportResponse: Decodable {
    let month: Int?
    let year: Int?
    let totalIncome: String?
    let totalExpense: String?
    let total: String?
    let categories: [TransactionCategoryResponse]?
    let biggestTransactions: [TransactionResponse]?
    let dailyCashFlow: [DailyCashFlowResponse]?
    let comparison: TransactionReportComparison?
    
    var totalIncomeDecimal: Decimal { CurrencyFormatter.parse(totalIncome) }
    var totalExpenseDecimal: Decimal { CurrencyFormatter.parse(totalExpense) }
    var totalDecimal: Decimal {
        if let total, !total.isEmpty {
            return CurrencyFormatter.parse(total)
        }
        return totalIncomeDecimal - totalExpenseDecimal
    }
    
    init(
        month: Int? = nil,
        year: Int? = nil,
        totalIncome: String? = nil,
        totalExpense: String? = nil,
        total: String? = nil,
        categories: [TransactionCategoryResponse]? = nil,
        biggestTransactions: [TransactionResponse]? = nil,
        dailyCashFlow: [DailyCashFlowResponse]? = nil,
        comparison: TransactionReportComparison? = nil
    ) {
        self.month = month
        self.year = year
        self.totalIncome = totalIncome
        self.totalExpense = totalExpense
        self.total = total
        self.categories = categories
        self.biggestTransactions = biggestTransactions
        self.dailyCashFlow = dailyCashFlow
        self.comparison = comparison
    }
}

struct TransactionReportComparison: Decodable {
    let incomeGrowthPercentage: Double?
    let expenseGrowthPercentage: Double?
    let netGrowthPercentage: Double?
    let previousMonthIncome: String?
    let previousMonthExpense: String?
    let previousMonthTotal: String?
    
    init(
        incomeGrowthPercentage: Double? = nil,
        expenseGrowthPercentage: Double? = nil,
        netGrowthPercentage: Double? = nil,
        previousMonthIncome: String? = nil,
        previousMonthExpense: String? = nil,
        previousMonthTotal: String? = nil
    ) {
        self.incomeGrowthPercentage = incomeGrowthPercentage
        self.expenseGrowthPercentage = expenseGrowthPercentage
        self.netGrowthPercentage = netGrowthPercentage
        self.previousMonthIncome = previousMonthIncome
        self.previousMonthExpense = previousMonthExpense
        self.previousMonthTotal = previousMonthTotal
    }
}

struct DailyCashFlowResponse: Decodable {
    let date: String?
    let income: Decimal?
    let expense: Decimal?
    let net: Decimal?
    
    init(
        date: String? = nil,
        income: Decimal? = nil,
        expense: Decimal? = nil,
        net: Decimal? = nil
    ) {
        self.date = date
        self.income = income
        self.expense = expense
        self.net = net
    }
}

// MARK: - Transaction Date Grouping
struct TransactionDateGroup: Identifiable {
    let date: String
    let formattedDate: String
    let transactions: [TransactionResponse]
    
    var id: String { date }
}

// MARK: - Create / Update Requests
struct CreateTransactionRequest: Encodable {
    let description: String
    let amount: String
    let type: String       // "INCOME" or "EXPENSE"
    let date: String?      // "2026-11-06"
    let categoryId: Int?
    let recurringId: Int?
    
    init(
        description: String,
        amount: String,
        type: String,
        date: String? = nil,
        categoryId: Int? = nil,
        recurringId: Int? = nil
    ) {
        self.description = description
        self.amount = amount
        self.type = type
        self.date = date
        self.categoryId = categoryId
        self.recurringId = recurringId
    }
}

struct UpdateTransactionRequest: Encodable {
    let description: String
    let amount: String
    let type: String
    let date: String?
    let categoryId: Int?
    let recurringId: Int?
    
    init(
        description: String,
        amount: String,
        type: String,
        date: String? = nil,
        categoryId: Int? = nil,
        recurringId: Int? = nil
    ) {
        self.description = description
        self.amount = amount
        self.type = type
        self.date = date
        self.categoryId = categoryId
        self.recurringId = recurringId
    }
}

// MARK: - Bulk Transaction Requests
struct CreateBulkTransactionRequest: Encodable {
    let transactions: [CreateTransactionRequest]
}

struct BulkUpdateTransactionCategoryRequest: Encodable {
    let transactionIds: [Int]
    let categoryId: Int?
}

// MARK: - Import Transactions
struct ImportTransactionResponse: Decodable, Identifiable {
    var id: String {
        if let txId = transaction?.id { return "\(txId)" }
        return UUID().uuidString
    }
    let transaction: TransactionResponse?
    let isDuplicate: Bool?
    let existingTransaction: TransactionResponse?
}

// MARK: - Category Requests
struct CreateTransactionCategoryRequest: Encodable {
    let name: String
    let icon: String?
    let parentId: Int?
    let budget: Decimal?
    
    init(name: String, icon: String? = nil, parentId: Int? = nil, budget: Decimal? = nil) {
        self.name = name
        self.icon = icon
        self.parentId = parentId
        self.budget = budget
    }
}

struct UpdateTransactionCategoryRequest: Encodable {
    let name: String
    let icon: String?
    let parentId: Int?
    let budget: Decimal?
    
    init(name: String, icon: String? = nil, parentId: Int? = nil, budget: Decimal? = nil) {
        self.name = name
        self.icon = icon
        self.parentId = parentId
        self.budget = budget
    }
}

// MARK: - Recurring Transaction Requests & Responses
enum RecurrencePeriod: String, Codable, CaseIterable, Identifiable {
    case DAILY, WEEKLY, MONTHLY, YEARLY
    
    var id: String { rawValue }
    
    var displayName: String {
        switch self {
        case .DAILY: return "Daily"
        case .WEEKLY: return "Weekly"
        case .MONTHLY: return "Monthly"
        case .YEARLY: return "Yearly"
        }
    }
}

struct CreateRecurringTransactionRequest: Encodable {
    let name: String
    let period: RecurrencePeriod
    let frequency: Int
    let startDate: String // "yyyy-MM-dd"
}

struct UpdateRecurringTransactionRequest: Encodable {
    let name: String?
    let period: RecurrencePeriod?
    let frequency: Int?
    let startDate: String? // "yyyy-MM-dd"
}

struct RecurringTransactionOccurrenceResponse: Decodable, Identifiable {
    let id: Int?
    let transactionId: Int?
    let date: String?
    let description: String?
    let amount: String?
    let type: String?
    let category: TransactionCategoryResponse?
    let isExists: Bool?
    let status: String? // "EXISTING" atau "UPCOMING"
    
    var idString: String {
        if let id { return "\(id)" }
        return "\(transactionId ?? 0)-\(date ?? "")-\(description ?? "")"
    }
}

// MARK: - Transaction Chart Report
struct TransactionChartResponse: Decodable, Identifiable {
    var id: String { date ?? label ?? UUID().uuidString }
    let date: String?
    let label: String?
    let income: Decimal?
    let expense: Decimal?
    let net: Decimal?
    
    init(
        date: String? = nil,
        label: String? = nil,
        income: Decimal? = nil,
        expense: Decimal? = nil,
        net: Decimal? = nil
    ) {
        self.date = date
        self.label = label
        self.income = income
        self.expense = expense
        self.net = net
    }
}

// MARK: - Transaction Integrations
struct TransactionIntegrationResponse: Decodable, Identifiable {
    let id: Int
    let integrationName: String?
    let status: String?
    let integrationDate: String?
    let userId: String?
}

struct TransactionIntegrationLogResponse: Decodable, Identifiable {
    let id: Int
    let timestamp: String?
    let sender: String?
    let content: String?
    let status: String?
    let userId: String?
}
