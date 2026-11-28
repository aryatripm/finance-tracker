import Foundation

/// Lightweight in-app test runner for validating ViewModels against Mock Services.
/// Can be invoked directly or during development/testing.
@MainActor
final class ViewModelUnitTests {
    
    static func runAllTests() async {
        print("🧪 [TEST] Running ViewModel Unit Tests...")
        var passed = 0
        var failed = 0
        
        func assert(_ condition: Bool, _ message: String) {
            if condition {
                passed += 1
                print("  ✅ PASS: \(message)")
            } else {
                failed += 1
                print("  ❌ FAIL: \(message)")
            }
            fflush(stdout)
        }
        
        // MARK: - 1. AuthViewModel Tests
        do {
            let mockAuth = MockAuthService()
            let mockKeychain = MockKeychainHelper()
            let appState = AppState(keychain: mockKeychain, authService: mockAuth)
            let vm = AuthViewModel(authService: mockAuth)
            
            // Empty validation
            vm.username = ""
            vm.password = ""
            await vm.login(appState: appState)
            assert(vm.errorMessage != nil, "AuthViewModel validates empty username/password")
            assert(!appState.isAuthenticated, "AppState remains unauthenticated on empty inputs")
            
            // Successful login
            vm.username = "aryamajiah"
            vm.password = "secret123"
            await vm.login(appState: appState)
            assert(vm.errorMessage == nil, "AuthViewModel clears error on valid login")
            assert(appState.isAuthenticated, "AppState is authenticated after successful login")
            assert(mockKeychain.read(key: .accessToken) == "mock-jwt-token", "Access token saved to Keychain")
            
            // Failed login
            mockAuth.shouldFail = true
            let failedVM = AuthViewModel(authService: mockAuth)
            failedVM.username = "wronguser"
            failedVM.password = "wrongpass"
            await failedVM.login(appState: appState)
            assert(failedVM.errorMessage != nil, "AuthViewModel captures error on API failure")
        }
        
        // MARK: - 2. TransactionListViewModel Tests
        do {
            let mockService = MockTransactionService()
            let vm = TransactionListViewModel(transactionService: mockService)
            
            await vm.loadInitialData()
            assert(!vm.transactions.isEmpty, "TransactionListViewModel loads initial transactions")
            assert(vm.overview != nil, "TransactionListViewModel loads overview")
            assert(!vm.categories.isEmpty, "TransactionListViewModel loads categories")
            
            // Filter tests
            vm.selectedFilter = .income
            assert(vm.filteredTransactions.allSatisfy { $0.isIncome }, "Filter .income filters correctly")
            vm.selectedFilter = .expense
            assert(vm.filteredTransactions.allSatisfy { $0.isExpense }, "Filter .expense filters correctly")
            vm.selectedFilter = .all
            assert(vm.filteredTransactions.count == vm.transactions.count, "Filter .all shows all transactions")
            
            // Category filter test
            if let firstCat = vm.categories.first {
                vm.selectCategory(firstCat.id)
                assert(vm.selectedCategoryId == firstCat.id, "Category filter is selected")
                assert(vm.filteredTransactions.allSatisfy { $0.category?.id == firstCat.id }, "Filtered transactions match selected category")
                vm.selectCategory(firstCat.id)
                assert(vm.selectedCategoryId == nil, "Toggling selected category clears filter")
            }
            
            // Date range filter test
            vm.applyDatePreset(.last30Days)
            assert(vm.isDateFilterActive, "Date range filter is active after preset applied")
            assert(vm.startDateFilter != nil && vm.endDateFilter != nil, "Date range preset sets start and end dates")
            vm.clearDateFilter()
            assert(!vm.isDateFilterActive, "clearDateFilter() clears date filter")
            
            // Reset all filters test
            vm.selectedFilter = .income
            vm.searchText = "Gaji"
            assert(vm.isAnyFilterActive, "isAnyFilterActive detects active filters")
            assert(vm.serverFilterString.contains("type eq INCOME"), "serverFilterString includes type filter")
            assert(vm.serverFilterString.contains("description lk \"Gaji\""), "serverFilterString includes description search")
            vm.resetAllFilters()
            assert(!vm.isAnyFilterActive, "resetAllFilters() resets all filter properties")
            assert(vm.serverFilterString.isEmpty, "serverFilterString is empty after reset")
            
            // Server filter application test
            vm.selectedFilter = .expense
            await vm.applyFilters()
            assert(vm.transactions.allSatisfy { $0.isExpense }, "applyFilters() loads filtered transactions from service")
            vm.resetAllFilters()
            await vm.applyFilters()
            
            // Grouping test
            assert(!vm.groupedTransactions.isEmpty, "Transactions are grouped by date")
            
            // Delete test
            let countBefore = vm.transactions.count
            if let first = vm.transactions.first {
                vm.confirmDelete(transaction: first)
                assert(vm.isShowingDeleteConfirmation, "Delete confirmation flag is set")
                await vm.executeDelete()
                assert(vm.transactions.count == countBefore - 1, "Transaction is removed after executeDelete()")
            }
        }
        
        // MARK: - 3. TransactionFormViewModel Tests
        do {
            let mockService = MockTransactionService()
            let categories = [TransactionCategoryResponse(id: 1, name: "Gaji")]
            let vm = TransactionFormViewModel(transactionService: mockService, categories: categories)
            
            // Empty description validation
            vm.description = ""
            vm.amountString = "50000"
            await vm.save()
            assert(vm.errorMessage != nil, "TransactionForm validates empty description")
            assert(!vm.isSuccess, "TransactionForm does not succeed on empty description")
            
            // Invalid amount validation
            vm.description = "Test"
            vm.amountString = "-100"
            await vm.save()
            assert(vm.errorMessage != nil, "TransactionForm validates non-positive amount")
            
            // Successful create
            vm.description = "Beli Kopi"
            vm.amountString = "25000"
            vm.type = "EXPENSE"
            vm.selectedCategoryId = 1
            await vm.save()
            assert(vm.errorMessage == nil, "TransactionForm clears error on valid create")
            assert(vm.isSuccess, "TransactionForm succeeds on valid create")
        }
        
        // MARK: - 4. AssetListViewModel Tests
        do {
            let mockService = MockAssetService()
            let vm = AssetListViewModel(assetService: mockService)
            
            await vm.loadInitialData()
            assert(!vm.assets.isEmpty, "AssetListViewModel loads initial assets")
            assert(vm.summary != nil, "AssetListViewModel loads summary")
            
            // Filter by type
            vm.selectedTypeFilter = .STOCK
            assert(vm.filteredAssets.allSatisfy { $0.type == .STOCK }, "Asset filter .STOCK works")
            
            // Search filter
            vm.selectedTypeFilter = nil
            vm.searchText = "BBCA"
            assert(vm.filteredAssets.count == 1, "Asset search filters by symbol")
            assert(vm.serverFilterString.contains("name lk \"BBCA\""), "AssetListViewModel serverFilterString includes search text")
            vm.searchText = "nonexistent"
            assert(vm.filteredAssets.isEmpty, "Asset search returns empty for nonexistent query")
            
            // Server filter application
            vm.searchText = ""
            vm.selectedTypeFilter = .STOCK
            await vm.applyFilters()
            assert(vm.assets.allSatisfy { $0.type == .STOCK }, "AssetListViewModel applyFilters() reloads from service")
            vm.selectedTypeFilter = nil
            await vm.applyFilters()
            
            // Delete asset
            vm.searchText = ""
            let countBefore = vm.assets.count
            if let first = vm.assets.first {
                vm.confirmDelete(asset: first)
                assert(vm.isShowingDeleteConfirmation, "Asset delete confirmation flag is set")
                await vm.executeDelete()
                assert(vm.assets.count == countBefore - 1, "Asset is removed after executeDelete()")
            }
        }
        
        // MARK: - 5. AssetFormViewModel Tests
        do {
            let mockService = MockAssetService()
            let vm = AssetFormViewModel(assetService: mockService)
            
            // Computed live preview
            vm.quantityString = "100"
            vm.purchasePriceString = "5000"
            vm.currentPriceString = "6000"
            assert(vm.quantityDecimal == 100, "AssetForm parses quantity correctly")
            assert(vm.purchasePriceDecimal == 5000, "AssetForm parses purchase price correctly")
            assert(vm.currentPriceDecimal == 6000, "AssetForm parses current price correctly")
            assert(vm.totalCostPreview == 500_000, "AssetForm computes totalCostPreview")
            assert(vm.totalValuePreview == 600_000, "AssetForm computes totalValuePreview")
            assert(vm.profitLossPreview == 100_000, "AssetForm computes unrealized profit preview")
            
            // Save asset
            vm.name = "Telkom Indonesia"
            vm.symbol = "TLKM"
            vm.type = .STOCK
            await vm.save()
            assert(vm.isSuccess, "AssetForm successfully creates asset")
        }
        
        // MARK: - 6. ProfileViewModel Tests
        do {
            let mockProfile = MockProfileService()
            let mockKeychain = MockKeychainHelper()
            let appState = AppState(keychain: mockKeychain, authService: MockAuthService())
            appState.login(token: "test-token", refreshToken: "test-refresh")
            
            let vm = ProfileViewModel(profileService: mockProfile)
            await vm.fetchProfile()
            assert(vm.user?.username == "aryamajiah", "ProfileViewModel fetches user profile")
            
            vm.logout(appState: appState)
            assert(!appState.isAuthenticated, "ProfileViewModel logout clears AppState authentication")
            assert(mockKeychain.read(key: .accessToken) == nil, "ProfileViewModel logout clears Keychain")
        }
        
        // MARK: - 7. HomeDashboardViewModel Tests
        do {
            let mockService = MockTransactionService()
            let vm = HomeDashboardViewModel(transactionService: mockService)
            
            await vm.loadInitialData()
            assert(vm.overview != nil, "HomeDashboardViewModel loads overview")
            assert(vm.report != nil, "HomeDashboardViewModel loads report")
            assert(!vm.budgetCategories.isEmpty, "HomeDashboardViewModel computes budget categories")
            assert(!vm.groupedRecentTransactions.isEmpty, "HomeDashboardViewModel groups recent transactions per day")
            
            // Cash flow tests
            assert(vm.todayNetCashFlow == 1150000, "HomeDashboardViewModel computes todayNetCashFlow correctly")
            assert(vm.monthNetCashFlow == 14650000, "HomeDashboardViewModel computes monthNetCashFlow correctly")
            
            // Comparison tests
            assert(!vm.yesterdayComparisonString.isEmpty, "HomeDashboardViewModel formats yesterdayComparisonString")
            assert(vm.monthComparisonPercentage == 12.0, "HomeDashboardViewModel extracts monthComparisonPercentage from report")
            assert(vm.monthComparisonString.contains("from last month"), "HomeDashboardViewModel formats monthComparisonString")
            
            // Budget calculations
            if let firstBudget = vm.budgetCategories.first {
                assert(firstBudget.hasBudget, "Budget category has budget")
                assert(firstBudget.budgetUsageRatio > 0, "Budget category computes budget usage ratio")
            }
            
            // Uncategorized transactions (notification)
            assert(vm.uncategorizedCount > 0, "HomeDashboardViewModel detects uncategorized transactions")
            assert(vm.uncategorizedTransactions.allSatisfy { $0.category == nil }, "All uncategorized items have nil category")
            
            // Error handling tests
            let failingService = MockTransactionService()
            failingService.shouldFail = true
            failingService.failureError = .unauthorized
            var unauthorizedCalled = false
            let failingVM = HomeDashboardViewModel(transactionService: failingService) {
                unauthorizedCalled = true
            }
            await failingVM.loadInitialData()
            assert(failingVM.errorMessage != nil, "HomeDashboardViewModel captures error on failure")
            assert(unauthorizedCalled, "HomeDashboardViewModel triggers onUnauthorized on 401 error")
        }
        
        // MARK: - 8. Transaction Extended Services Tests
        do {
            let mockService = MockTransactionService()
            
            // Transaction Detail & Bulk
            let txDetail = try? await mockService.getTransaction(id: 1)
            assert(txDetail != nil, "TransactionService gets transaction detail by ID")
            
            let bulkReq = CreateBulkTransactionRequest(transactions: [
                CreateTransactionRequest(description: "Bulk 1", amount: "10000", type: "EXPENSE"),
                CreateTransactionRequest(description: "Bulk 2", amount: "20000", type: "EXPENSE")
            ])
            let bulkCreated = try? await mockService.createTransactionBulk(request: bulkReq)
            assert(bulkCreated?.count == 2, "TransactionService creates bulk transactions")
            
            let bulkUpdateReq = BulkUpdateTransactionCategoryRequest(transactionIds: [1, 2], categoryId: 1)
            let bulkUpdated = try? await mockService.bulkUpdateCategory(request: bulkUpdateReq)
            assert(bulkUpdated?.count == 2, "TransactionService bulk updates categories")
            
            let files = [FileUploadData(data: Data(), fileName: "bca_statement.csv", mimeType: "text/csv")]
            let imported = try? await mockService.importTransactions(files: files)
            assert(imported != nil, "TransactionService imports transactions")
            
            // Categories CRUD
            let newCat = try? await mockService.createCategory(request: CreateTransactionCategoryRequest(name: "Pendidikan", budget: 2000000))
            assert(newCat?.name == "Pendidikan", "TransactionCategoryService creates category")
            
            if let catId = newCat?.id {
                let updatedCat = try? await mockService.updateCategory(id: catId, request: UpdateTransactionCategoryRequest(name: "Edukasi"))
                assert(updatedCat?.name == "Edukasi", "TransactionCategoryService updates category")
                
                let fetchedCat = try? await mockService.getCategory(id: catId)
                assert(fetchedCat?.name == "Edukasi", "TransactionCategoryService gets category detail")
                
                try? await mockService.deleteCategory(id: catId)
            }
            
            let parents = try? await mockService.listParentCategories(page: 0, size: 10, filter: "", sort: "id")
            assert(parents != nil, "TransactionCategoryService lists parent categories")
            
            // Recurring Transactions
            let recurringList = try? await mockService.listRecurringTransactions(page: 0, size: 10, filter: "", sort: "id")
            assert(recurringList?.data?.isEmpty == false, "RecurringTransactionService lists recurring transactions")
            
            let recurringDetail = try? await mockService.getRecurringTransaction(id: 1)
            assert(recurringDetail?.name?.contains("Netflix") == true, "RecurringTransactionService gets recurring transaction detail")
            
            let newRecurring = try? await mockService.createRecurringTransaction(request: CreateRecurringTransactionRequest(
                name: "Spotify",
                period: .MONTHLY,
                frequency: 1,
                startDate: "2026-11-01"
            ))
            assert(newRecurring != nil, "RecurringTransactionService creates recurring transaction")
            
            let occurrences = try? await mockService.getRecurringOccurrences(startDate: "2026-11-01", endDate: "2026-11-30")
            assert(occurrences?.isEmpty == false, "RecurringTransactionService previews occurrences")
            
            // RecurringTransactionsViewModel Test (Next payment & Calendar)
            let recurringVM = RecurringTransactionsViewModel(transactionService: mockService)
            await recurringVM.loadInitialData()
            assert(!recurringVM.rules.isEmpty, "RecurringTransactionsViewModel loads rules")
            assert(recurringVM.totalRulesCount != nil, "RecurringTransactionsViewModel tracks totalRulesCount")
            assert(!recurringVM.occurrences.isEmpty, "RecurringTransactionsViewModel loads occurrences")
            if let firstRule = recurringVM.rules.first {
                let info = recurringVM.nextPaymentInfo(for: firstRule)
                assert(!info.formattedDate.isEmpty, "RecurringTransactionsViewModel computes next payment info")
            }
            assert(!recurringVM.calendarDays().isEmpty, "RecurringTransactionsViewModel provides calendar days")
            
            // CategoryListViewModel Test (Parent & Children hierarchy)
            let catVM = CategoryListViewModel(transactionService: mockService)
            await catVM.loadInitialData()
            assert(!catVM.categories.isEmpty, "CategoryListViewModel loads categories")
            assert(!catVM.groupedHierarchy.isEmpty, "CategoryListViewModel groups parent & children categories")
            assert(!catVM.standaloneCategories.isEmpty, "CategoryListViewModel separates standalone categories")
            
            // Reports Chart
            let chart = try? await mockService.getTransactionsChart(month: 11, year: 2026, groupBy: "daily", monthsBack: nil, categoryIds: nil, filter: nil)
            assert(chart?.isEmpty == false, "TransactionReportService gets transactions chart")
            
            let catChart = try? await mockService.getCategoriesChart(filter: "")
            assert(catChart?.isEmpty == false, "TransactionReportService gets categories chart")
            
            // Integrations & Logs
            let integrations = try? await mockService.listIntegrations(page: 0, size: 10, filter: "", sort: "id")
            assert(integrations?.data?.isEmpty == false, "TransactionIntegrationService lists integrations")
            
            let logs = try? await mockService.listIntegrationLogs(page: 0, size: 10, filter: "", sort: "id")
            assert(logs?.data?.isEmpty == false, "TransactionIntegrationService lists integration logs")
            
            // MARK: - 8. Navigation & Scroll Accessibility Tests
            assert(HomeNavigationRoute.allCases.count == 4, "HomeNavigationRoute provides 4 subpage routes")
            assert(HomeNavigationRoute.allCases.contains(.recurring), "HomeNavigationRoute contains recurring")
            assert(HomeNavigationRoute.allCases.contains(.categories), "HomeNavigationRoute contains categories")
            assert(HomeNavigationRoute.allCases.contains(.transactions), "HomeNavigationRoute contains transactions")
            assert(HomeNavigationRoute.allCases.contains(.report), "HomeNavigationRoute contains report")
            
            // Scroll & bottom reached logic validation
            func computeScrollVisibility(offset: CGFloat, lastOffset: CGFloat, containerHeight: CGFloat, contentHeight: CGFloat) -> Bool {
                // Returns true if hidden
                if offset >= -20 { return false } // near top
                if containerHeight > 0 && contentHeight > containerHeight {
                    let distanceFromBottom = (contentHeight + offset) - containerHeight
                    if distanceFromBottom <= 40 { return true } // reached bottom
                }
                let delta = offset - lastOffset
                if delta < -10 { return true } // scrolling down
                if delta > 10 { return false } // scrolling up
                return false
            }
            
            assert(!computeScrollVisibility(offset: 0, lastOffset: 0, containerHeight: 700, contentHeight: 1400), "Scroll logic shows bar at top of page")
            assert(computeScrollVisibility(offset: -100, lastOffset: -20, containerHeight: 700, contentHeight: 1400), "Scroll logic hides bar when scrolling down")
            assert(!computeScrollVisibility(offset: -80, lastOffset: -120, containerHeight: 700, contentHeight: 1400), "Scroll logic restores bar when scrolling up")
            assert(computeScrollVisibility(offset: -680, lastOffset: -680, containerHeight: 700, contentHeight: 1400), "Scroll logic hides bar when user reaches bottom of page")
            
            // MARK: - 9. ReportViewModel Tests (Budget, Recurring, Trend Chart, Pie Chart, Calendar)
            let reportVM = ReportViewModel(transactionService: mockService)
            await reportVM.loadInitialData()
            assert(reportVM.report != nil, "ReportViewModel loads monthly report")
            assert(!reportVM.budgetCategories.isEmpty, "ReportViewModel computes budget categories")
            assert(reportVM.totalBudget > 0, "ReportViewModel computes total budget")
            assert(reportVM.totalBudgetUsed > 0, "ReportViewModel computes total budget used")
            assert(reportVM.totalBudgetRemaining >= 0, "ReportViewModel computes total budget remaining")
            
            // Recurring in month
            assert(!reportVM.recurringOccurrences.isEmpty, "ReportViewModel loads recurring occurrences in month")
            assert(reportVM.totalRecurringAmount > 0, "ReportViewModel computes total recurring amount")
            
            // Trend chart with filters (daily, weekly, monthly)
            assert(!reportVM.chartItems.isEmpty, "ReportViewModel loads daily chart items")
            await reportVM.setGroupBy(.weekly)
            assert(reportVM.selectedGroupBy == .weekly, "ReportViewModel switches to weekly groupBy")
            assert(!reportVM.chartItems.isEmpty, "ReportViewModel loads weekly chart items")
            await reportVM.setGroupBy(.monthly)
            assert(reportVM.selectedGroupBy == .monthly, "ReportViewModel switches to monthly groupBy")
            assert(!reportVM.chartItems.isEmpty, "ReportViewModel loads monthly chart items")
            
            // Category Pie chart slices
            assert(!reportVM.categorySlices.isEmpty, "ReportViewModel computes category pie slices")
            let totalPct = reportVM.categorySlices.reduce(0.0) { $0 + $1.percentage }
            assert(abs(totalPct - 100.0) < 1.0, "ReportViewModel pie slices total approximately 100%")
            
            // Daily cash flow calendar
            let calDays = reportVM.calendarDays
            assert(calDays.count >= 28, "ReportViewModel provides daily cash flow calendar days")
            assert(reportVM.selectedCalendarDay != nil, "ReportViewModel selects a default calendar day")
            if let activeDay = calDays.first(where: { $0.isCurrentMonth && $0.hasActivity }) {
                reportVM.selectCalendarDay(activeDay)
                assert(reportVM.selectedCalendarDay?.id == activeDay.id, "ReportViewModel selects active calendar day")
            }
            
            // MARK: - 10. Backend DTO & JSON Serialization Audit Tests
            let decoder = JSONDecoder()
            
            // TransactionResponse decoding
            let txJSON = """
            {
              "id": 101,
              "description": "Coffee",
              "amount": "25000.00",
              "type": "EXPENSE",
              "date": "2026-11-21",
              "category": {
                "id": 5,
                "name": "Food & Beverage",
                "icon": "cup.and.saucer.fill",
                "budget": "500000.00",
                "usedBudget": "150000.00",
                "remainingBudget": "350000.00",
                "allocationPercentage": 30.0
              }
            }
            """.data(using: .utf8)!
            let decodedTx = try? decoder.decode(TransactionResponse.self, from: txJSON)
            assert(decodedTx?.id == 101, "TransactionResponse decodes from Jackson JSON")
            assert(decodedTx?.amountDecimal == 25000, "TransactionResponse decodes amount to Decimal")
            assert(decodedTx?.category?.name == "Food & Beverage", "TransactionResponse embeds category correctly")
            assert(decodedTx?.category?.remainingBudgetDecimal == 350000, "TransactionCategoryResponse computes remaining budget")
            
            // TransactionChartResponse decoding
            let chartJSON = """
            {
              "date": "2026-11-21",
              "label": "21 Nov",
              "income": 1500000.00,
              "expense": 250000.00,
              "net": 1250000.00
            }
            """.data(using: .utf8)!
            let decodedChart = try? decoder.decode(TransactionChartResponse.self, from: chartJSON)
            assert(decodedChart?.net == 1250000, "TransactionChartResponse decodes BigDecimal to Decimal")
            assert(decodedChart?.label == "21 Nov", "TransactionChartResponse preserves label")
            
            // RecurringTransactionOccurrenceResponse decoding
            let occJSON = """
            {
              "id": 1,
              "transactionId": 10,
              "date": "2026-11-25",
              "description": "Netflix Subscription",
              "amount": "186000.00",
              "type": "EXPENSE",
              "isExists": false,
              "status": "UPCOMING"
            }
            """.data(using: .utf8)!
            let decodedOcc = try? decoder.decode(RecurringTransactionOccurrenceResponse.self, from: occJSON)
            assert(decodedOcc?.status == "UPCOMING", "RecurringTransactionOccurrenceResponse decodes status")
            assert(decodedOcc?.isExists == false, "RecurringTransactionOccurrenceResponse decodes isExists")
            
            // AssetResponse decoding
            let assetJSON = """
            {
              "id": 20,
              "name": "Apple Inc.",
              "type": "STOCK",
              "symbol": "AAPL",
              "quantity": 10.5,
              "purchasePrice": 150.00,
              "currentPrice": 175.50,
              "currency": "USD",
              "purchaseDate": "2026-05-10",
              "notes": "Long term hold",
              "totalCost": 1575.00,
              "totalValue": 1842.75,
              "profitLoss": 267.75,
              "profitLossPercentage": 17.00
            }
            """.data(using: .utf8)!
            let decodedAsset = try? decoder.decode(AssetResponse.self, from: assetJSON)
            assert(decodedAsset?.type == .STOCK, "AssetResponse decodes AssetType enum")
            assert(decodedAsset?.totalValue == 1842.75, "AssetResponse decodes totalValue")
            assert(decodedAsset?.isProfitable == true, "AssetResponse determines profitability correctly")
            
            // AssetSummaryResponse decoding
            let summaryJSON = """
            {
              "totalCost": 50000000.00,
              "totalValue": 65000000.00,
              "totalProfitLoss": 15000000.00,
              "totalProfitLossPercentage": 30.00,
              "breakdown": [
                {
                  "type": "STOCK",
                  "count": 3,
                  "totalCost": 30000000.00,
                  "totalValue": 42000000.00,
                  "profitLoss": 12000000.00
                }
              ]
            }
            """.data(using: .utf8)!
            let decodedSummary = try? decoder.decode(AssetSummaryResponse.self, from: summaryJSON)
            assert(decodedSummary?.totalProfitLoss == 15000000, "AssetSummaryResponse decodes total profit loss")
            assert(decodedSummary?.breakdown?.first?.type == .STOCK, "AssetSummaryResponse decodes breakdown type")
            
            // TransactionReportResponse decoding
            let reportJSON = """
            {
              "month": 11,
              "year": 2026,
              "totalIncome": "15000000.00",
              "totalExpense": "6500000.00",
              "total": "8500000.00",
              "dailyCashFlow": [
                {
                  "date": "2026-11-21",
                  "income": 1500000.00,
                  "expense": 250000.00,
                  "net": 1250000.00
                }
              ],
              "comparison": {
                "incomeGrowthPercentage": 12.5,
                "expenseGrowthPercentage": -5.2,
                "netGrowthPercentage": 24.1,
                "previousMonthIncome": "13500000.00",
                "previousMonthExpense": "6850000.00",
                "previousMonthTotal": "6650000.00"
              }
            }
            """.data(using: .utf8)!
            let decodedReport = try? decoder.decode(TransactionReportResponse.self, from: reportJSON)
            assert(decodedReport?.totalDecimal == 8500000, "TransactionReportResponse decodes total net")
            assert(decodedReport?.dailyCashFlow?.first?.net == 1250000, "DailyCashFlowResponse decodes net amount")
            assert(decodedReport?.comparison?.incomeGrowthPercentage == 12.5, "TransactionReportComparison decodes growth")
        }
        
        print("🏁 [TEST] Results: \(passed) Passed, \(failed) Failed.")
        fflush(stdout)
        let summary = "Passed: \(passed), Failed: \(failed)"
        try? summary.write(toFile: "/tmp/finance_tracker_test_results.txt", atomically: true, encoding: .utf8)
    }
}
