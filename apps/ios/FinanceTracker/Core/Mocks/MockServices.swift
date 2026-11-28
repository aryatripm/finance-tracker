import Foundation

// MARK: - Mock Keychain Helper

final class MockKeychainHelper: KeychainHelperProtocol, @unchecked Sendable {
    private var storage: [KeychainHelper.Key: String] = [:]
    
    func save(_ value: String, key: KeychainHelper.Key) {
        storage[key] = value
    }
    
    func read(key: KeychainHelper.Key) -> String? {
        storage[key]
    }
    
    func delete(key: KeychainHelper.Key) {
        storage.removeValue(forKey: key)
    }
    
    func clearAll() {
        storage.removeAll()
    }
}

// MARK: - Mock Auth Service

final class MockAuthService: AuthServiceProtocol, @unchecked Sendable {
    var shouldFail = false
    var failureError: NetworkError = .unauthorized
    
    var mockLoginResponse = LoginResponse(
        token: "mock-jwt-token",
        refreshToken: "mock-jwt-refresh-token"
    )
    
    var mockUser = UserResponse(
        id: "1",
        username: "demo",
        email: "demo@example.com",
        role: RoleResponse(id: 1, name: "ADMIN")
    )
    
    func login(request: LoginRequest) async throws -> LoginResponse {
        if shouldFail { throw failureError }
        return mockLoginResponse
    }
    
    func getCurrentUser() async throws -> UserResponse {
        if shouldFail { throw failureError }
        return mockUser
    }
}

// MARK: - Mock Transaction Service

final class MockTransactionService: TransactionServiceProtocol, @unchecked Sendable {
    var shouldFail = false
    var failureError: NetworkError = .serverError("Mock error")
    
    var mockOverview = TransactionOverviewResponse(
        totalTodayIncome: "1500000",
        totalTodayExpense: "350000",
        recentTransactions: [
            TransactionResponse(
                id: 1,
                description: "Monthly Salary",
                amount: "15000000",
                type: "INCOME",
                date: "2026-11-14",
                category: TransactionCategoryResponse(id: 4, name: "Salary & Income")
            ),
            TransactionResponse(
                id: 2,
                description: "Lunch with Team",
                amount: "50000",
                type: "EXPENSE",
                date: "2026-11-14",
                category: TransactionCategoryResponse(id: 101, name: "Food & Dining")
            ),
            TransactionResponse(
                id: 3,
                description: "Coffee & Snack",
                amount: "28000",
                type: "EXPENSE",
                date: "2026-11-14",
                category: nil
            ),
            TransactionResponse(
                id: 4,
                description: "Gasoline Fuel",
                amount: "45000",
                type: "EXPENSE",
                date: "2026-11-13",
                category: TransactionCategoryResponse(id: 201, name: "Fuel & Gas")
            ),
            TransactionResponse(
                id: 5,
                description: "Bank Transfer",
                amount: "120000",
                type: "EXPENSE",
                date: "2026-11-13",
                category: nil
            )
        ]
    )
    
    var mockReport = TransactionReportResponse(
        month: 11,
        year: 2026,
        totalIncome: "25000000",
        totalExpense: "10350000",
        total: "14650000",
        categories: [
            TransactionCategoryResponse(id: 1, name: "Food & Dining", budget: "3000000", usedBudget: "1850000", remainingBudget: "1150000"),
            TransactionCategoryResponse(id: 2, name: "Transportation", budget: "1500000", usedBudget: "1200000", remainingBudget: "300000"),
            TransactionCategoryResponse(id: 3, name: "Shopping", budget: "2000000", usedBudget: "500000", remainingBudget: "1500000"),
            TransactionCategoryResponse(id: 4, name: "Entertainment", budget: "1000000", usedBudget: "950000", remainingBudget: "50000")
        ],
        dailyCashFlow: [
            DailyCashFlowResponse(date: "2026-11-01", income: 15000000, expense: 500000, net: 14500000),
            DailyCashFlowResponse(date: "2026-11-04", income: 0, expense: 350000, net: -350000),
            DailyCashFlowResponse(date: "2026-11-08", income: 4500000, expense: 250000, net: 4250000),
            DailyCashFlowResponse(date: "2026-11-11", income: 0, expense: 175000, net: -175000),
            DailyCashFlowResponse(date: "2026-11-13", income: 500000, expense: 200000, net: 300000),
            DailyCashFlowResponse(date: "2026-11-14", income: 1500000, expense: 350000, net: 1150000),
            DailyCashFlowResponse(date: "2026-11-20", income: 0, expense: 375000, net: -375000),
            DailyCashFlowResponse(date: "2026-11-25", income: 0, expense: 186000, net: -186000),
            DailyCashFlowResponse(date: "2026-11-28", income: 0, expense: 86900, net: -86900)
        ],
        comparison: TransactionReportComparison(
            incomeGrowthPercentage: 15.0,
            expenseGrowthPercentage: 5.0,
            netGrowthPercentage: 12.0,
            previousMonthIncome: "22000000",
            previousMonthExpense: "9800000",
            previousMonthTotal: "12200000"
        )
    )
    
    var mockTransactions: [TransactionResponse] = [
        TransactionResponse(
            id: 1,
            description: "Monthly Salary",
            amount: "15000000",
            type: "INCOME",
            date: "2026-11-14",
            category: TransactionCategoryResponse(id: 4, name: "Salary & Income")
        ),
        TransactionResponse(
            id: 2,
            description: "Lunch with Team",
            amount: "50000",
            type: "EXPENSE",
            date: "2026-11-14",
            category: TransactionCategoryResponse(id: 101, name: "Food & Dining")
        ),
        TransactionResponse(
            id: 3,
            description: "Coffee & Snack",
            amount: "28000",
            type: "EXPENSE",
            date: "2026-11-14",
            category: nil
        ),
        TransactionResponse(
            id: 4,
            description: "Gasoline Fuel",
            amount: "45000",
            type: "EXPENSE",
            date: "2026-11-13",
            category: TransactionCategoryResponse(id: 201, name: "Fuel & Gas")
        ),
        TransactionResponse(
            id: 5,
            description: "Fresh Groceries",
            amount: "175000",
            type: "EXPENSE",
            date: "2026-11-11",
            category: TransactionCategoryResponse(id: 102, name: "Groceries & Supplies")
        ),
        TransactionResponse(
            id: 6,
            description: "Freelance Project Bonus",
            amount: "4500000",
            type: "INCOME",
            date: "2026-11-08",
            category: TransactionCategoryResponse(id: 4, name: "Salary & Income")
        ),
        TransactionResponse(
            id: 7,
            description: "Electricity & Utilities",
            amount: "285000",
            type: "EXPENSE",
            date: "2026-11-05",
            category: TransactionCategoryResponse(id: 302, name: "Internet & WiFi")
        ),
        TransactionResponse(
            id: 8,
            description: "Mutual Fund Investment",
            amount: "1500000",
            type: "EXPENSE",
            date: "2026-11-01",
            category: TransactionCategoryResponse(id: 5, name: "Investments & Savings")
        )
    ]
    
    var mockCategories: [TransactionCategoryResponse] = [
        // Parent Category 1: Living Essentials
        TransactionCategoryResponse(
            id: 1,
            name: "Living Essentials",
            icon: "cart.fill",
            parent: nil,
            children: [
                TransactionCategoryResponse(id: 101, name: "Food & Dining", icon: "fork.knife", parent: nil, budget: "2500000", usedBudget: "1850000", remainingBudget: "650000", allocationPercentage: 62.0),
                TransactionCategoryResponse(id: 102, name: "Groceries & Supplies", icon: "basket.fill", parent: nil, budget: "1500000", usedBudget: "650000", remainingBudget: "850000", allocationPercentage: 38.0)
            ],
            budget: "4000000",
            usedBudget: "2500000",
            remainingBudget: "1500000",
            allocationPercentage: 35.0
        ),
        TransactionCategoryResponse(id: 101, name: "Food & Dining", icon: "fork.knife", parent: TransactionCategoryResponse(id: 1, name: "Living Essentials"), budget: "2500000", usedBudget: "1850000", remainingBudget: "650000", allocationPercentage: 62.0),
        TransactionCategoryResponse(id: 102, name: "Groceries & Supplies", icon: "basket.fill", parent: TransactionCategoryResponse(id: 1, name: "Living Essentials"), budget: "1500000", usedBudget: "650000", remainingBudget: "850000", allocationPercentage: 38.0),
        
        // Parent Category 2: Transportation
        TransactionCategoryResponse(
            id: 2,
            name: "Transportation",
            icon: "car.fill",
            parent: nil,
            children: [
                TransactionCategoryResponse(id: 201, name: "Fuel & Gas", icon: "fuelpump.fill", parent: nil, budget: "1000000", usedBudget: "700000", remainingBudget: "300000", allocationPercentage: 67.0),
                TransactionCategoryResponse(id: 202, name: "Parking & Tolls", icon: "parkingsign.circle.fill", parent: nil, budget: "500000", usedBudget: "250000", remainingBudget: "250000", allocationPercentage: 33.0)
            ],
            budget: "1500000",
            usedBudget: "950000",
            remainingBudget: "550000",
            allocationPercentage: 15.0
        ),
        TransactionCategoryResponse(id: 201, name: "Fuel & Gas", icon: "fuelpump.fill", parent: TransactionCategoryResponse(id: 2, name: "Transportation"), budget: "1000000", usedBudget: "700000", remainingBudget: "300000", allocationPercentage: 67.0),
        TransactionCategoryResponse(id: 202, name: "Parking & Tolls", icon: "parkingsign.circle.fill", parent: TransactionCategoryResponse(id: 2, name: "Transportation"), budget: "500000", usedBudget: "250000", remainingBudget: "250000", allocationPercentage: 33.0),
        
        // Parent Category 3: Bills & Subscriptions
        TransactionCategoryResponse(
            id: 3,
            name: "Bills & Subscriptions",
            icon: "repeat",
            parent: nil,
            children: [
                TransactionCategoryResponse(id: 301, name: "Streaming & Media", icon: "tv.fill", parent: nil, budget: "400000", usedBudget: "272900", remainingBudget: "127100", allocationPercentage: 34.0),
                TransactionCategoryResponse(id: 302, name: "Internet & WiFi", icon: "wifi", parent: nil, budget: "800000", usedBudget: "524000", remainingBudget: "276000", allocationPercentage: 66.0)
            ],
            budget: "1200000",
            usedBudget: "796900",
            remainingBudget: "403100",
            allocationPercentage: 12.0
        ),
        TransactionCategoryResponse(id: 301, name: "Streaming & Media", icon: "tv.fill", parent: TransactionCategoryResponse(id: 3, name: "Bills & Subscriptions"), budget: "400000", usedBudget: "272900", remainingBudget: "127100", allocationPercentage: 34.0),
        TransactionCategoryResponse(id: 302, name: "Internet & WiFi", icon: "wifi", parent: TransactionCategoryResponse(id: 3, name: "Bills & Subscriptions"), budget: "800000", usedBudget: "524000", remainingBudget: "276000", allocationPercentage: 66.0),
        
        // Standalone Categories
        TransactionCategoryResponse(id: 4, name: "Salary & Income", icon: "banknote.fill", parent: nil, children: nil, budget: "0", usedBudget: "0", remainingBudget: "0"),
        TransactionCategoryResponse(id: 5, name: "Investments & Savings", icon: "chart.line.uptrend.xyaxis", parent: nil, children: nil, budget: "5000000", usedBudget: "5000000", remainingBudget: "0")
    ]
    
    func getOverview() async throws -> TransactionOverviewResponse {
        if shouldFail { throw failureError }
        return mockOverview
    }
    
    func getReport(month: Int?, year: Int?) async throws -> TransactionReportResponse {
        if shouldFail { throw failureError }
        return mockReport
    }
    
    func listTransactions(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionResponse]> {
        if shouldFail { throw failureError }
        var result = mockTransactions
        if !filter.isEmpty {
            if filter.contains("type eq INCOME") {
                result = result.filter { $0.isIncome }
            } else if filter.contains("type eq EXPENSE") {
                result = result.filter { $0.isExpense }
            }
            if let match = filter.range(of: #"category\.id eq (\d+)"#, options: .regularExpression) {
                let sub = String(filter[match])
                if let idStr = sub.split(separator: " ").last, let id = Int(idStr) {
                    result = result.filter { $0.category?.id == id }
                }
            }
            if let match = filter.range(of: #"date ge (\d{4}-\d{2}-\d{2})"#, options: .regularExpression) {
                let sub = String(filter[match])
                if let dateStr = sub.split(separator: " ").last {
                    result = result.filter { ($0.date ?? "") >= String(dateStr) }
                }
            }
            if let match = filter.range(of: #"date le (\d{4}-\d{2}-\d{2})"#, options: .regularExpression) {
                let sub = String(filter[match])
                if let dateStr = sub.split(separator: " ").last {
                    result = result.filter { ($0.date ?? "") <= String(dateStr) }
                }
            }
            if let match = filter.range(of: #"description lk "([^"]+)""#, options: .regularExpression) {
                let sub = String(filter[match])
                let term = sub.replacingOccurrences(of: "description lk \"", with: "").replacingOccurrences(of: "\"", with: "").lowercased()
                result = result.filter { ($0.description ?? "").lowercased().contains(term) }
            }
        }
        let startIndex = min(page * size, result.count)
        let endIndex = min(startIndex + size, result.count)
        let pagedData = Array(result[startIndex..<endIndex])
        let totalPages = max(1, Int(ceil(Double(result.count) / Double(size))))
        
        return WebResponse(
            data: pagedData,
            paging: PagingResponse(currentPage: page, totalPage: totalPages, size: size, totalItem: result.count)
        )
    }
    
    func listCategories() async throws -> [TransactionCategoryResponse] {
        if shouldFail { throw failureError }
        return mockCategories
    }
    
    func createTransaction(request: CreateTransactionRequest) async throws -> TransactionResponse {
        if shouldFail { throw failureError }
        let newTx = TransactionResponse(
            id: (mockTransactions.map(\.id).max() ?? 0) + 1,
            description: request.description,
            amount: request.amount,
            type: request.type,
            date: request.date,
            category: mockCategories.first { $0.id == request.categoryId }
        )
        mockTransactions.insert(newTx, at: 0)
        return newTx
    }
    
    func updateTransaction(id: Int, request: UpdateTransactionRequest) async throws -> TransactionResponse {
        if shouldFail { throw failureError }
        let updated = TransactionResponse(
            id: id,
            description: request.description,
            amount: request.amount,
            type: request.type,
            date: request.date,
            category: mockCategories.first { $0.id == request.categoryId }
        )
        if let idx = mockTransactions.firstIndex(where: { $0.id == id }) {
            mockTransactions[idx] = updated
        }
        return updated
    }
    
    func deleteTransaction(id: Int) async throws {
        if shouldFail { throw failureError }
        mockTransactions.removeAll { $0.id == id }
    }
    
    func getTransaction(id: Int) async throws -> TransactionResponse {
        if shouldFail { throw failureError }
        guard let item = mockTransactions.first(where: { $0.id == id }) else {
            throw NetworkError.notFound
        }
        return item
    }
    
    func createTransactionBulk(request: CreateBulkTransactionRequest) async throws -> [TransactionResponse] {
        if shouldFail { throw failureError }
        var created: [TransactionResponse] = []
        for req in request.transactions {
            let tx = try await createTransaction(request: req)
            created.append(tx)
        }
        return created
    }
    
    func importTransactions(files: [FileUploadData]) async throws -> [ImportTransactionResponse] {
        if shouldFail { throw failureError }
        return mockTransactions.map { tx in
            ImportTransactionResponse(transaction: tx, isDuplicate: false, existingTransaction: nil)
        }
    }
    
    func bulkUpdateCategory(request: BulkUpdateTransactionCategoryRequest) async throws -> [TransactionResponse] {
        if shouldFail { throw failureError }
        let targetCat = mockCategories.first { $0.id == request.categoryId }
        var updatedList: [TransactionResponse] = []
        for id in request.transactionIds {
            if let idx = mockTransactions.firstIndex(where: { $0.id == id }) {
                let current = mockTransactions[idx]
                let updated = TransactionResponse(
                    id: current.id,
                    description: current.description,
                    amount: current.amount,
                    type: current.type,
                    date: current.date,
                    category: targetCat,
                    recurring: current.recurring,
                    user: current.user
                )
                mockTransactions[idx] = updated
                updatedList.append(updated)
            }
        }
        return updatedList
    }
    
    func listCategories(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionCategoryResponse]> {
        if shouldFail { throw failureError }
        return WebResponse(
            data: mockCategories,
            paging: PagingResponse(currentPage: 0, totalPage: 1, size: size, totalItem: mockCategories.count)
        )
    }
    
    func listParentCategories(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionCategoryResponse]> {
        if shouldFail { throw failureError }
        let parents = mockCategories.filter { $0.parent == nil }
        return WebResponse(
            data: parents,
            paging: PagingResponse(currentPage: 0, totalPage: 1, size: size, totalItem: parents.count)
        )
    }
    
    func getCategory(id: Int) async throws -> TransactionCategoryResponse {
        if shouldFail { throw failureError }
        guard let cat = mockCategories.first(where: { $0.id == id }) else {
            throw NetworkError.notFound
        }
        return cat
    }
    
    func createCategory(request: CreateTransactionCategoryRequest) async throws -> TransactionCategoryResponse {
        if shouldFail { throw failureError }
        let newCat = TransactionCategoryResponse(
            id: (mockCategories.map(\.id).max() ?? 0) + 1,
            name: request.name,
            icon: request.icon,
            budget: request.budget?.description
        )
        mockCategories.append(newCat)
        return newCat
    }
    
    func updateCategory(id: Int, request: UpdateTransactionCategoryRequest) async throws -> TransactionCategoryResponse {
        if shouldFail { throw failureError }
        let updated = TransactionCategoryResponse(
            id: id,
            name: request.name,
            icon: request.icon,
            budget: request.budget?.description
        )
        if let idx = mockCategories.firstIndex(where: { $0.id == id }) {
            mockCategories[idx] = updated
        }
        return updated
    }
    
    func deleteCategory(id: Int) async throws {
        if shouldFail { throw failureError }
        mockCategories.removeAll { $0.id == id }
    }
    
    func listRecurringTransactions(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[RecurringTransactionResponse]> {
        if shouldFail { throw failureError }
        let dummy = [
            RecurringTransactionResponse(id: 1, name: "Netflix Premium", period: "MONTHLY", frequency: 1, startDate: "2026-11-25", amount: "186000", type: "EXPENSE", category: mockCategories.first { $0.id == 301 }),
            RecurringTransactionResponse(id: 2, name: "Spotify Family", period: "MONTHLY", frequency: 1, startDate: "2026-11-28", amount: "86900", type: "EXPENSE", category: mockCategories.first { $0.id == 301 }),
            RecurringTransactionResponse(id: 3, name: "Internet Biznet 100Mbps", period: "MONTHLY", frequency: 1, startDate: "2026-11-20", amount: "375000", type: "EXPENSE", category: mockCategories.first { $0.id == 302 }),
            RecurringTransactionResponse(id: 4, name: "iCloud+ 2TB", period: "MONTHLY", frequency: 1, startDate: "2026-12-01", amount: "149000", type: "EXPENSE", category: mockCategories.first { $0.id == 301 }),
            RecurringTransactionResponse(id: 5, name: "Gym Membership", period: "MONTHLY", frequency: 1, startDate: "2026-12-05", amount: "450000", type: "EXPENSE", category: mockCategories.first { $0.id == 1 })
        ]
        let startIndex = min(page * size, dummy.count)
        let endIndex = min(startIndex + size, dummy.count)
        let pagedData = Array(dummy[startIndex..<endIndex])
        let totalPages = max(1, Int(ceil(Double(dummy.count) / Double(size))))
        return WebResponse(
            data: pagedData,
            paging: PagingResponse(currentPage: page, totalPage: totalPages, size: size, totalItem: dummy.count)
        )
    }
    
    func getRecurringTransaction(id: Int) async throws -> RecurringTransactionResponse {
        if shouldFail { throw failureError }
        return RecurringTransactionResponse(id: id, name: "Netflix Premium", period: "MONTHLY", frequency: 1, startDate: "2026-11-25", amount: "186000", type: "EXPENSE", category: mockCategories.first { $0.id == 301 })
    }
    
    func createRecurringTransaction(request: CreateRecurringTransactionRequest) async throws -> RecurringTransactionResponse {
        if shouldFail { throw failureError }
        return RecurringTransactionResponse(id: 10, name: request.name, period: request.period.rawValue, frequency: request.frequency, startDate: request.startDate, amount: "100000", type: "EXPENSE", category: nil)
    }
    
    func updateRecurringTransaction(id: Int, request: UpdateRecurringTransactionRequest) async throws -> RecurringTransactionResponse {
        if shouldFail { throw failureError }
        return RecurringTransactionResponse(id: id, name: request.name ?? "Updated", period: request.period?.rawValue ?? "MONTHLY", frequency: request.frequency ?? 1, startDate: request.startDate ?? "2026-11-01", amount: "100000", type: "EXPENSE", category: nil)
    }
    
    func deleteRecurringTransaction(id: Int) async throws {
        if shouldFail { throw failureError }
    }
    
    func getRecurringOccurrences(startDate: String, endDate: String) async throws -> [RecurringTransactionOccurrenceResponse] {
        if shouldFail { throw failureError }
        return [
            RecurringTransactionOccurrenceResponse(
                id: 3,
                transactionId: 3,
                date: "2026-11-20",
                description: "Internet Biznet 100Mbps Payment",
                amount: "375000",
                type: "EXPENSE",
                category: mockCategories.first { $0.id == 302 },
                isExists: true,
                status: "EXISTING"
            ),
            RecurringTransactionOccurrenceResponse(
                id: 2,
                transactionId: 1,
                date: "2026-11-25",
                description: "Netflix Premium 4K",
                amount: "186000",
                type: "EXPENSE",
                category: mockCategories.first { $0.id == 301 },
                isExists: false,
                status: "UPCOMING"
            ),
            RecurringTransactionOccurrenceResponse(
                id: 3,
                transactionId: 2,
                date: "2026-11-28",
                description: "Spotify Family",
                amount: "86900",
                type: "EXPENSE",
                category: mockCategories.first { $0.id == 301 },
                isExists: false,
                status: "UPCOMING"
            ),
            RecurringTransactionOccurrenceResponse(
                id: 4,
                transactionId: 4,
                date: "2026-11-10",
                description: "Electricity Bill",
                amount: "450000",
                type: "EXPENSE",
                category: mockCategories.first { $0.id == 3 },
                isExists: true,
                status: "EXISTING"
            )
        ]
    }
    
    func getTransactionsChart(month: Int?, year: Int?, groupBy: String, monthsBack: Int?, categoryIds: [Int]?, filter: String?) async throws -> [TransactionChartResponse] {
        if shouldFail { throw failureError }
        switch groupBy.lowercased() {
        case "weekly":
            return [
                TransactionChartResponse(date: "2026-11-01", label: "W1 (1-7 Nov)", income: 15500000, expense: 850000, net: 14650000),
                TransactionChartResponse(date: "2026-11-08", label: "W2 (8-14 Nov)", income: 6500000, expense: 975000, net: 5525000),
                TransactionChartResponse(date: "2026-11-15", label: "W3 (15-21 Nov)", income: 2000000, expense: 620000, net: 1380000),
                TransactionChartResponse(date: "2026-11-22", label: "W4 (22-28 Nov)", income: 1000000, expense: 450000, net: 550000)
            ]
        case "monthly":
            return [
                TransactionChartResponse(date: "2026-06-01", label: "Jun", income: 18000000, expense: 9500000, net: 8500000),
                TransactionChartResponse(date: "2026-07-01", label: "Jul", income: 19500000, expense: 10200000, net: 9300000),
                TransactionChartResponse(date: "2026-08-01", label: "Aug", income: 21000000, expense: 11000000, net: 10000000),
                TransactionChartResponse(date: "2026-09-01", label: "Sep", income: 22000000, expense: 9800000, net: 12200000),
                TransactionChartResponse(date: "2026-10-01", label: "Oct", income: 23500000, expense: 10100000, net: 13400000),
                TransactionChartResponse(date: "2026-11-01", label: "Nov", income: 25000000, expense: 10350000, net: 14650000)
            ]
        default: // "daily"
            return [
                TransactionChartResponse(date: "2026-11-01", label: "01 Nov", income: 15000000, expense: 500000, net: 14500000),
                TransactionChartResponse(date: "2026-11-04", label: "04 Nov", income: 0, expense: 350000, net: -350000),
                TransactionChartResponse(date: "2026-11-08", label: "08 Nov", income: 4500000, expense: 250000, net: 4250000),
                TransactionChartResponse(date: "2026-11-11", label: "11 Nov", income: 0, expense: 175000, net: -175000),
                TransactionChartResponse(date: "2026-11-13", label: "13 Nov", income: 500000, expense: 200000, net: 300000),
                TransactionChartResponse(date: "2026-11-14", label: "14 Nov", income: 1500000, expense: 350000, net: 1150000),
                TransactionChartResponse(date: "2026-11-20", label: "20 Nov", income: 0, expense: 375000, net: -375000),
                TransactionChartResponse(date: "2026-11-25", label: "25 Nov", income: 0, expense: 186000, net: -186000),
                TransactionChartResponse(date: "2026-11-28", label: "28 Nov", income: 0, expense: 86900, net: -86900)
            ]
        }
    }
    
    func getCategoriesChart(filter: String) async throws -> [TransactionCount] {
        if shouldFail { throw failureError }
        return [
            TransactionCount(description: "Food & Dining", expense: 1850000, income: 0),
            TransactionCount(description: "Transportation", expense: 1200000, income: 0)
        ]
    }
    
    func listIntegrations(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionIntegrationResponse]> {
        if shouldFail { throw failureError }
        return WebResponse(
            data: [
                TransactionIntegrationResponse(id: 1, integrationName: "BCA Email Statement", status: "ACTIVE", integrationDate: "2026-11-01T00:00:00", userId: "1")
            ],
            paging: PagingResponse(currentPage: 0, totalPage: 1, size: size, totalItem: 1)
        )
    }
    
    func listIntegrationLogs(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionIntegrationLogResponse]> {
        if shouldFail { throw failureError }
        return WebResponse(
            data: [
                TransactionIntegrationLogResponse(id: 1, timestamp: "2026-11-14T08:00:00", sender: "bca@bca.co.id", content: "Transfer Rp 50.000", status: "SUCCESS", userId: "1")
            ],
            paging: PagingResponse(currentPage: 0, totalPage: 1, size: size, totalItem: 1)
        )
    }
}

// MARK: - Mock Asset Service

final class MockAssetService: AssetServiceProtocol, @unchecked Sendable {
    var shouldFail = false
    var failureError: NetworkError = .serverError("Mock error")
    
    var mockSummary = AssetSummaryResponse(
        totalCost: 100000000,
        totalValue: 125000000,
        totalProfitLoss: 25000000,
        totalProfitLossPercentage: 25.0,
        breakdown: [
            AssetTypeBreakdown(type: .STOCK, count: 1, totalCost: 60000000, totalValue: 75000000, profitLoss: 15000000),
            AssetTypeBreakdown(type: .GOLD, count: 1, totalCost: 40000000, totalValue: 50000000, profitLoss: 10000000)
        ]
    )
    
    var mockAssets: [AssetResponse] = [
        AssetResponse(
            id: 1,
            name: "Bank Central Asia",
            type: .STOCK,
            symbol: "BBCA",
            quantity: 1000,
            purchasePrice: 9000,
            currentPrice: 10250,
            currency: "IDR",
            purchaseDate: "2026-01-15T00:00:00Z",
            notes: "Blue chip banking",
            totalCost: 9000000,
            totalValue: 10250000,
            profitLoss: 1250000,
            profitLossPercentage: 13.88
        )
    ]
    
    func getSummary() async throws -> AssetSummaryResponse {
        if shouldFail { throw failureError }
        return mockSummary
    }
    
    func listAssets(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[AssetResponse]> {
        if shouldFail { throw failureError }
        var result = mockAssets
        if !filter.isEmpty {
            if let match = filter.range(of: #"type eq (\w+)"#, options: .regularExpression) {
                let sub = String(filter[match])
                if let typeStr = sub.split(separator: " ").last, let type = AssetType(rawValue: String(typeStr)) {
                    result = result.filter { $0.type == type }
                }
            }
            if let match = filter.range(of: #"name lk "([^"]+)""#, options: .regularExpression) {
                let sub = String(filter[match])
                let term = sub.replacingOccurrences(of: "name lk \"", with: "").replacingOccurrences(of: "\"", with: "").lowercased()
                result = result.filter { ($0.name ?? "").lowercased().contains(term) || ($0.symbol ?? "").lowercased().contains(term) }
            }
        }
        let startIndex = min(page * size, result.count)
        let endIndex = min(startIndex + size, result.count)
        let pagedData = Array(result[startIndex..<endIndex])
        let totalPages = max(1, Int(ceil(Double(result.count) / Double(size))))
        return WebResponse(
            data: pagedData,
            paging: PagingResponse(currentPage: page, totalPage: totalPages, size: size, totalItem: result.count)
        )
    }
    
    func getAsset(id: Int) async throws -> AssetResponse {
        if shouldFail { throw failureError }
        guard let item = mockAssets.first(where: { $0.id == id }) else {
            throw NetworkError.notFound
        }
        return item
    }
    
    func createAsset(request: CreateAssetRequest) async throws -> AssetResponse {
        if shouldFail { throw failureError }
        let current = request.currentPrice ?? request.purchasePrice
        let newAsset = AssetResponse(
            id: (mockAssets.map(\.id).max() ?? 0) + 1,
            name: request.name,
            type: request.type,
            symbol: request.symbol,
            quantity: request.quantity,
            purchasePrice: request.purchasePrice,
            currentPrice: current,
            currency: request.currency,
            purchaseDate: request.purchaseDate,
            notes: request.notes,
            totalCost: request.quantity * request.purchasePrice,
            totalValue: request.quantity * current,
            profitLoss: (request.quantity * current) - (request.quantity * request.purchasePrice),
            profitLossPercentage: 0
        )
        mockAssets.insert(newAsset, at: 0)
        return newAsset
    }
    
    func updateAsset(id: Int, request: UpdateAssetRequest) async throws -> AssetResponse {
        if shouldFail { throw failureError }
        let qty = request.quantity ?? 1
        let pPrice = request.purchasePrice ?? 1
        let current = request.currentPrice ?? pPrice
        let updated = AssetResponse(
            id: id,
            name: request.name,
            type: request.type,
            symbol: request.symbol,
            quantity: request.quantity,
            purchasePrice: request.purchasePrice,
            currentPrice: request.currentPrice,
            currency: request.currency,
            purchaseDate: request.purchaseDate,
            notes: request.notes,
            totalCost: qty * pPrice,
            totalValue: qty * current,
            profitLoss: (qty * current) - (qty * pPrice),
            profitLossPercentage: 0
        )
        if let idx = mockAssets.firstIndex(where: { $0.id == id }) {
            mockAssets[idx] = updated
        }
        return updated
    }
    
    func deleteAsset(id: Int) async throws {
        if shouldFail { throw failureError }
        mockAssets.removeAll { $0.id == id }
    }
}

// MARK: - Mock Profile Service

final class MockProfileService: ProfileServiceProtocol, @unchecked Sendable {
    var shouldFail = false
    var failureError: NetworkError = .serverError("Mock profile error")
    
    var mockUser = UserResponse(
        id: "1",
        username: "demo",
        email: "demo@example.com",
        role: RoleResponse(id: 1, name: "ADMIN")
    )
    
    func getProfile() async throws -> UserResponse {
        if shouldFail { throw failureError }
        return mockUser
    }
}
