import Foundation

final class TransactionService: TransactionServiceProtocol, Sendable {
    private let apiClient: any APIClientProtocol
    
    init(apiClient: any APIClientProtocol = APIClient.shared) {
        self.apiClient = apiClient
    }
    
    // MARK: - Transaction Core
    
    /// Mengambil ringkasan data transaksi (overview)
    func getOverview() async throws -> TransactionOverviewResponse {
        try await apiClient.request(.transactionOverview(), expecting: TransactionOverviewResponse.self)
    }
    
    /// Mengambil detail satu transaksi berdasarkan ID
    func getTransaction(id: Int) async throws -> TransactionResponse {
        try await apiClient.request(.getTransaction(id: id), expecting: TransactionResponse.self)
    }
    
    /// Mengambil daftar transaksi dengan pagination & filter
    func listTransactions(
        page: Int,
        size: Int = 20,
        filter: String = "",
        sort: String = "date desc"
    ) async throws -> WebResponse<[TransactionResponse]> {
        try await apiClient.requestWithPaging(
            .listTransactions(page: page, size: size, filter: filter, sort: sort),
            expecting: [TransactionResponse].self
        )
    }
    
    /// Membuat transaksi tunggal baru
    func createTransaction(request: CreateTransactionRequest) async throws -> TransactionResponse {
        try await apiClient.request(.createTransaction(), body: request, expecting: TransactionResponse.self)
    }
    
    /// Membuat transaksi massal (bulk)
    func createTransactionBulk(request: CreateBulkTransactionRequest) async throws -> [TransactionResponse] {
        try await apiClient.request(.createTransactionBulk(), body: request, expecting: [TransactionResponse].self)
    }
    
    /// Memperbarui transaksi yang sudah ada
    func updateTransaction(id: Int, request: UpdateTransactionRequest) async throws -> TransactionResponse {
        try await apiClient.request(.updateTransaction(id: id), body: request, expecting: TransactionResponse.self)
    }
    
    /// Menghapus transaksi berdasarkan ID
    func deleteTransaction(id: Int) async throws {
        try await apiClient.requestVoid(.deleteTransaction(id: id))
    }
    
    /// Mengunggah berkas rekening koran untuk import transaksi (multipart)
    func importTransactions(files: [FileUploadData]) async throws -> [ImportTransactionResponse] {
        try await apiClient.uploadMultipart(.importTransactions(), files: files, fieldName: "files", expecting: [ImportTransactionResponse].self)
    }
    
    /// Memperbarui kategori beberapa transaksi sekaligus (bulk update)
    func bulkUpdateCategory(request: BulkUpdateTransactionCategoryRequest) async throws -> [TransactionResponse] {
        try await apiClient.request(.bulkUpdateTransactionCategory(), body: request, expecting: [TransactionResponse].self)
    }
    
    // MARK: - Transaction Categories
    
    /// Mengambil daftar kategori dengan pagination
    func listCategories(
        page: Int,
        size: Int = 100,
        filter: String = "",
        sort: String = "name asc"
    ) async throws -> WebResponse<[TransactionCategoryResponse]> {
        try await apiClient.requestWithPaging(
            .listTransactionCategories(page: page, size: size, filter: filter, sort: sort),
            expecting: [TransactionCategoryResponse].self
        )
    }
    
    /// Mengambil daftar kategori induk (parent categories)
    func listParentCategories(
        page: Int,
        size: Int = 100,
        filter: String = "",
        sort: String = "name asc"
    ) async throws -> WebResponse<[TransactionCategoryResponse]> {
        try await apiClient.requestWithPaging(
            .listTransactionCategoryParents(page: page, size: size, filter: filter, sort: sort),
            expecting: [TransactionCategoryResponse].self
        )
    }
    
    /// Mengambil detail kategori transaksi berdasarkan ID
    func getCategory(id: Int) async throws -> TransactionCategoryResponse {
        try await apiClient.request(.getTransactionCategory(id: id), expecting: TransactionCategoryResponse.self)
    }
    
    /// Membuat kategori transaksi baru
    func createCategory(request: CreateTransactionCategoryRequest) async throws -> TransactionCategoryResponse {
        try await apiClient.request(.createTransactionCategory(), body: request, expecting: TransactionCategoryResponse.self)
    }
    
    /// Memperbarui kategori transaksi
    func updateCategory(id: Int, request: UpdateTransactionCategoryRequest) async throws -> TransactionCategoryResponse {
        try await apiClient.request(.updateTransactionCategory(id: id), body: request, expecting: TransactionCategoryResponse.self)
    }
    
    /// Menghapus kategori transaksi berdasarkan ID
    func deleteCategory(id: Int) async throws {
        try await apiClient.requestVoid(.deleteTransactionCategory(id: id))
    }
    
    /// Mengambil seluruh daftar kategori (helper array unwrap)
    func listCategories() async throws -> [TransactionCategoryResponse] {
        let response = try await apiClient.requestWithPaging(
            .listTransactionCategories(page: 0, size: 100, filter: "", sort: "name asc"),
            expecting: [TransactionCategoryResponse].self
        )
        return response.data ?? []
    }
    
    // MARK: - Recurring Transactions
    
    /// Mengambil daftar recurring transactions
    func listRecurringTransactions(
        page: Int,
        size: Int = 20,
        filter: String = "",
        sort: String = "id desc"
    ) async throws -> WebResponse<[RecurringTransactionResponse]> {
        try await apiClient.requestWithPaging(
            .listRecurringTransactions(page: page, size: size, filter: filter, sort: sort),
            expecting: [RecurringTransactionResponse].self
        )
    }
    
    /// Mengambil detail satu recurring transaction
    func getRecurringTransaction(id: Int) async throws -> RecurringTransactionResponse {
        try await apiClient.request(.getRecurringTransaction(id: id), expecting: RecurringTransactionResponse.self)
    }
    
    /// Membuat recurring transaction baru
    func createRecurringTransaction(request: CreateRecurringTransactionRequest) async throws -> RecurringTransactionResponse {
        try await apiClient.request(.createRecurringTransaction(), body: request, expecting: RecurringTransactionResponse.self)
    }
    
    /// Memperbarui recurring transaction
    func updateRecurringTransaction(id: Int, request: UpdateRecurringTransactionRequest) async throws -> RecurringTransactionResponse {
        try await apiClient.request(.updateRecurringTransaction(id: id), body: request, expecting: RecurringTransactionResponse.self)
    }
    
    /// Menghapus recurring transaction
    func deleteRecurringTransaction(id: Int) async throws {
        try await apiClient.requestVoid(.deleteRecurringTransaction(id: id))
    }
    
    /// Mengambil preview jadwal pembayaran berulang (occurrences)
    func getRecurringOccurrences(startDate: String, endDate: String) async throws -> [RecurringTransactionOccurrenceResponse] {
        try await apiClient.request(
            .previewRecurringOccurrences(startDate: startDate, endDate: endDate),
            expecting: [RecurringTransactionOccurrenceResponse].self
        )
    }
    
    // MARK: - Transaction Reports
    
    /// Mengambil laporan transaksi bulanan
    func getReport(month: Int? = nil, year: Int? = nil) async throws -> TransactionReportResponse {
        try await apiClient.request(.transactionReport(month: month, year: year), expecting: TransactionReportResponse.self)
    }
    
    /// Mengambil data chart transaksi berdasarkan filter kurun waktu / kategori
    func getTransactionsChart(
        month: Int? = nil,
        year: Int? = nil,
        groupBy: String = "daily",
        monthsBack: Int? = nil,
        categoryIds: [Int]? = nil,
        filter: String? = nil
    ) async throws -> [TransactionChartResponse] {
        try await apiClient.request(
            .transactionReportTransactionsChart(
                month: month,
                year: year,
                groupBy: groupBy,
                monthsBack: monthsBack,
                categoryIds: categoryIds,
                filter: filter
            ),
            expecting: [TransactionChartResponse].self
        )
    }
    
    /// Mengambil agregasi kategori untuk chart
    func getCategoriesChart(filter: String = "") async throws -> [TransactionCount] {
        try await apiClient.request(.transactionReportCategoriesChart(filter: filter), expecting: [TransactionCount].self)
    }
    
    // MARK: - Transaction Integrations
    
    /// Mengambil daftar konfigurasi integrasi transaksi
    func listIntegrations(
        page: Int,
        size: Int = 20,
        filter: String = "",
        sort: String = "id desc"
    ) async throws -> WebResponse<[TransactionIntegrationResponse]> {
        try await apiClient.requestWithPaging(
            .listTransactionIntegrations(page: page, size: size, filter: filter, sort: sort),
            expecting: [TransactionIntegrationResponse].self
        )
    }
    
    /// Mengambil log aktivitas integrasi transaksi
    func listIntegrationLogs(
        page: Int,
        size: Int = 20,
        filter: String = "",
        sort: String = "id desc"
    ) async throws -> WebResponse<[TransactionIntegrationLogResponse]> {
        try await apiClient.requestWithPaging(
            .listTransactionIntegrationLogs(page: page, size: size, filter: filter, sort: sort),
            expecting: [TransactionIntegrationLogResponse].self
        )
    }
}
