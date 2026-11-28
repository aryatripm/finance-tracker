import Foundation

enum HTTPMethod: String {
    case GET, POST, PUT, DELETE, PATCH
}

struct APIEndpoint {
    let method: HTTPMethod
    let path: String
    let queryItems: [URLQueryItem]?
    
    // MARK: - Auth
    static func login() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/auth/login", queryItems: nil)
    }
    
    static func refreshToken() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/auth/refresh-token", queryItems: nil)
    }
    
    static func currentProfile() -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/profiles/current", queryItems: nil)
    }
    
    // MARK: - Transactions
    static func transactionOverview() -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/overview", queryItems: nil)
    }
    
    static func listTransactions(page: Int = 0, size: Int = 10,
                                 filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func getTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/\(id)", queryItems: nil)
    }
    
    static func createTransaction() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/transactions/", queryItems: nil)
    }
    
    static func createTransactionBulk() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/transactions/bulk", queryItems: nil)
    }
    
    static func updateTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .PUT, path: "/transactions/\(id)", queryItems: nil)
    }
    
    static func deleteTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .DELETE, path: "/transactions/\(id)", queryItems: nil)
    }
    
    static func importTransactions() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/transactions/import", queryItems: nil)
    }
    
    static func bulkUpdateTransactionCategory() -> APIEndpoint {
        APIEndpoint(method: .PUT, path: "/transactions/bulk/category", queryItems: nil)
    }
    
    // MARK: - Transaction Categories
    static func listTransactionCategories(page: Int = 0, size: Int = 100,
                                          filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/categories/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func listTransactionCategoryParents(page: Int = 0, size: Int = 100,
                                               filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/categories/parents", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func getTransactionCategory(id: Int) -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/categories/\(id)", queryItems: nil)
    }
    
    static func createTransactionCategory() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/transactions/categories/", queryItems: nil)
    }
    
    static func updateTransactionCategory(id: Int) -> APIEndpoint {
        APIEndpoint(method: .PUT, path: "/transactions/categories/\(id)", queryItems: nil)
    }
    
    static func deleteTransactionCategory(id: Int) -> APIEndpoint {
        APIEndpoint(method: .DELETE, path: "/transactions/categories/\(id)", queryItems: nil)
    }
    
    // MARK: - Recurring Transactions
    static func listRecurringTransactions(page: Int = 0, size: Int = 10,
                                          filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/recurring/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func getRecurringTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/recurring/\(id)", queryItems: nil)
    }
    
    static func createRecurringTransaction() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/transactions/recurring/", queryItems: nil)
    }
    
    static func updateRecurringTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .PUT, path: "/transactions/recurring/\(id)", queryItems: nil)
    }
    
    static func deleteRecurringTransaction(id: Int) -> APIEndpoint {
        APIEndpoint(method: .DELETE, path: "/transactions/recurring/\(id)", queryItems: nil)
    }
    
    static func previewRecurringOccurrences(startDate: String, endDate: String) -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/recurring/occurrences", queryItems: [
            URLQueryItem(name: "startDate", value: startDate),
            URLQueryItem(name: "endDate", value: endDate),
        ])
    }
    
    // MARK: - Transaction Reports
    static func transactionReport(month: Int? = nil, year: Int? = nil) -> APIEndpoint {
        var items: [URLQueryItem] = []
        if let month { items.append(URLQueryItem(name: "month", value: "\(month)")) }
        if let year { items.append(URLQueryItem(name: "year", value: "\(year)")) }
        return APIEndpoint(method: .GET, path: "/transactions/reports/", queryItems: items.isEmpty ? nil : items)
    }
    
    static func transactionReportTransactionsChart(
        month: Int? = nil,
        year: Int? = nil,
        groupBy: String = "daily",
        monthsBack: Int? = nil,
        categoryIds: [Int]? = nil,
        filter: String? = nil
    ) -> APIEndpoint {
        var items: [URLQueryItem] = [
            URLQueryItem(name: "groupBy", value: groupBy)
        ]
        if let month { items.append(URLQueryItem(name: "month", value: "\(month)")) }
        if let year { items.append(URLQueryItem(name: "year", value: "\(year)")) }
        if let monthsBack { items.append(URLQueryItem(name: "monthsBack", value: "\(monthsBack)")) }
        if let categoryIds, !categoryIds.isEmpty {
            items.append(URLQueryItem(name: "categoryIds", value: categoryIds.map(String.init).joined(separator: ",")))
        }
        if let filter, !filter.isEmpty { items.append(URLQueryItem(name: "filter", value: filter)) }
        return APIEndpoint(method: .GET, path: "/transactions/reports/transactions", queryItems: items)
    }
    
    static func transactionReportCategoriesChart(filter: String = "") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/reports/categories", queryItems: [
            URLQueryItem(name: "filter", value: filter)
        ])
    }
    
    // MARK: - Transaction Integrations
    static func listTransactionIntegrations(page: Int = 0, size: Int = 10,
                                            filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/integrations/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func listTransactionIntegrationLogs(page: Int = 0, size: Int = 10,
                                               filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/transactions/integrations/logs/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    // MARK: - Assets
    static func listAssets(page: Int = 0, size: Int = 10,
                           filter: String = "", sort: String = "id") -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/assets/", queryItems: [
            URLQueryItem(name: "page", value: "\(page)"),
            URLQueryItem(name: "size", value: "\(size)"),
            URLQueryItem(name: "filter", value: filter),
            URLQueryItem(name: "sort", value: sort),
        ])
    }
    
    static func getAsset(id: Int) -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/assets/\(id)", queryItems: nil)
    }
    
    static func createAsset() -> APIEndpoint {
        APIEndpoint(method: .POST, path: "/assets/", queryItems: nil)
    }
    
    static func updateAsset(id: Int) -> APIEndpoint {
        APIEndpoint(method: .PUT, path: "/assets/\(id)", queryItems: nil)
    }
    
    static func deleteAsset(id: Int) -> APIEndpoint {
        APIEndpoint(method: .DELETE, path: "/assets/\(id)", queryItems: nil)
    }
    
    static func assetSummary() -> APIEndpoint {
        APIEndpoint(method: .GET, path: "/assets/summary", queryItems: nil)
    }
}
