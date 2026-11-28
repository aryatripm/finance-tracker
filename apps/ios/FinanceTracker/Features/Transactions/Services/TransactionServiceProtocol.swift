import Foundation

// MARK: - Sub-Protocols

protocol TransactionCoreServiceProtocol: Sendable {
    func getOverview() async throws -> TransactionOverviewResponse
    func getTransaction(id: Int) async throws -> TransactionResponse
    func listTransactions(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionResponse]>
    func createTransaction(request: CreateTransactionRequest) async throws -> TransactionResponse
    func createTransactionBulk(request: CreateBulkTransactionRequest) async throws -> [TransactionResponse]
    func updateTransaction(id: Int, request: UpdateTransactionRequest) async throws -> TransactionResponse
    func deleteTransaction(id: Int) async throws
    func importTransactions(files: [FileUploadData]) async throws -> [ImportTransactionResponse]
    func bulkUpdateCategory(request: BulkUpdateTransactionCategoryRequest) async throws -> [TransactionResponse]
}

protocol TransactionCategoryServiceProtocol: Sendable {
    func listCategories(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionCategoryResponse]>
    func listParentCategories(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionCategoryResponse]>
    func getCategory(id: Int) async throws -> TransactionCategoryResponse
    func createCategory(request: CreateTransactionCategoryRequest) async throws -> TransactionCategoryResponse
    func updateCategory(id: Int, request: UpdateTransactionCategoryRequest) async throws -> TransactionCategoryResponse
    func deleteCategory(id: Int) async throws
    func listCategories() async throws -> [TransactionCategoryResponse]
}

protocol RecurringTransactionServiceProtocol: Sendable {
    func listRecurringTransactions(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[RecurringTransactionResponse]>
    func getRecurringTransaction(id: Int) async throws -> RecurringTransactionResponse
    func createRecurringTransaction(request: CreateRecurringTransactionRequest) async throws -> RecurringTransactionResponse
    func updateRecurringTransaction(id: Int, request: UpdateRecurringTransactionRequest) async throws -> RecurringTransactionResponse
    func deleteRecurringTransaction(id: Int) async throws
    func getRecurringOccurrences(startDate: String, endDate: String) async throws -> [RecurringTransactionOccurrenceResponse]
}

protocol TransactionReportServiceProtocol: Sendable {
    func getReport(month: Int?, year: Int?) async throws -> TransactionReportResponse
    func getTransactionsChart(month: Int?, year: Int?, groupBy: String, monthsBack: Int?, categoryIds: [Int]?, filter: String?) async throws -> [TransactionChartResponse]
    func getCategoriesChart(filter: String) async throws -> [TransactionCount]
}

protocol TransactionIntegrationServiceProtocol: Sendable {
    func listIntegrations(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionIntegrationResponse]>
    func listIntegrationLogs(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[TransactionIntegrationLogResponse]>
}

// MARK: - Combined Protocol

protocol TransactionServiceProtocol:
    TransactionCoreServiceProtocol,
    TransactionCategoryServiceProtocol,
    RecurringTransactionServiceProtocol,
    TransactionReportServiceProtocol,
    TransactionIntegrationServiceProtocol {}

// MARK: - Default Implementations & Extensions

extension TransactionCoreServiceProtocol {
    func listTransactions(page: Int, size: Int = 20, filter: String = "", sort: String = "date desc") async throws -> WebResponse<[TransactionResponse]> {
        try await listTransactions(page: page, size: size, filter: filter, sort: sort)
    }
}

extension TransactionCategoryServiceProtocol {
    func listCategories(page: Int = 0, size: Int = 100, filter: String = "", sort: String = "name asc") async throws -> WebResponse<[TransactionCategoryResponse]> {
        try await listCategories(page: page, size: size, filter: filter, sort: sort)
    }
    
    func listParentCategories(page: Int = 0, size: Int = 100, filter: String = "", sort: String = "name asc") async throws -> WebResponse<[TransactionCategoryResponse]> {
        try await listParentCategories(page: page, size: size, filter: filter, sort: sort)
    }
    
    func listCategories() async throws -> [TransactionCategoryResponse] {
        let resp = try await listCategories(page: 0, size: 100, filter: "", sort: "name asc")
        return resp.data ?? []
    }
}

extension RecurringTransactionServiceProtocol {
    func listRecurringTransactions(page: Int = 0, size: Int = 20, filter: String = "", sort: String = "id desc") async throws -> WebResponse<[RecurringTransactionResponse]> {
        try await listRecurringTransactions(page: page, size: size, filter: filter, sort: sort)
    }
}

extension TransactionReportServiceProtocol {
    func getReport(month: Int? = nil, year: Int? = nil) async throws -> TransactionReportResponse {
        try await getReport(month: month, year: year)
    }
    
    func getTransactionsChart(
        month: Int? = nil,
        year: Int? = nil,
        groupBy: String = "daily",
        monthsBack: Int? = nil,
        categoryIds: [Int]? = nil,
        filter: String? = nil
    ) async throws -> [TransactionChartResponse] {
        try await getTransactionsChart(month: month, year: year, groupBy: groupBy, monthsBack: monthsBack, categoryIds: categoryIds, filter: filter)
    }
    
    func getCategoriesChart(filter: String = "") async throws -> [TransactionCount] {
        try await getCategoriesChart(filter: filter)
    }
}

extension TransactionIntegrationServiceProtocol {
    func listIntegrations(page: Int = 0, size: Int = 20, filter: String = "", sort: String = "id desc") async throws -> WebResponse<[TransactionIntegrationResponse]> {
        try await listIntegrations(page: page, size: size, filter: filter, sort: sort)
    }
    
    func listIntegrationLogs(page: Int = 0, size: Int = 20, filter: String = "", sort: String = "id desc") async throws -> WebResponse<[TransactionIntegrationLogResponse]> {
        try await listIntegrationLogs(page: page, size: size, filter: filter, sort: sort)
    }
}
