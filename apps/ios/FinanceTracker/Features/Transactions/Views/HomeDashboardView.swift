import SwiftUI

struct HomeDashboardView: View {
    @Environment(AppState.self) private var appState
    @State private var viewModel: HomeDashboardViewModel
    private var isShowingCreateTrigger: Binding<Bool>?
    private var navigationPathBinding: Binding<NavigationPath>?
    private var isMenuBarHiddenBinding: Binding<Bool>?
    
    @State private var localNavigationPath = NavigationPath()
    @State private var localIsMenuBarHidden = false
    
    private var effectiveNavigationPath: Binding<NavigationPath> {
        navigationPathBinding ?? $localNavigationPath
    }
    
    private var effectiveIsMenuBarHidden: Binding<Bool> {
        isMenuBarHiddenBinding ?? $localIsMenuBarHidden
    }
    
    init(
        viewModel: HomeDashboardViewModel? = nil,
        isShowingCreateTrigger: Binding<Bool>? = nil,
        navigationPath: Binding<NavigationPath>? = nil,
        isMenuBarHidden: Binding<Bool>? = nil
    ) {
        self.isShowingCreateTrigger = isShowingCreateTrigger
        self.navigationPathBinding = navigationPath
        self.isMenuBarHiddenBinding = isMenuBarHidden
        #if DEBUG
        if let vm = viewModel {
            _viewModel = State(initialValue: vm)
            return
        }
        if ProcessInfo.processInfo.arguments.contains("-UseMockData") {
            _viewModel = State(initialValue: HomeDashboardViewModel(transactionService: MockTransactionService()))
            return
        }
        #endif
        _viewModel = State(initialValue: viewModel ?? HomeDashboardViewModel())
    }
    
    var body: some View {
        NavigationStack(path: effectiveNavigationPath) {
            ScrollView {
                VStack(spacing: 24) {
                    // MARK: - Connection Error Banner
                    if let errorMessage = viewModel.errorMessage {
                        HStack(alignment: .top, spacing: 12) {
                            Image(systemName: "wifi.exclamationmark")
                                .font(.title3)
                                .foregroundStyle(Color.statusDestructive)
                                .padding(.top, 2)
                            
                            VStack(alignment: .leading, spacing: 6) {
                                Text("Error connecting to server")
                                    .font(.headline)
                                    .foregroundStyle(Color.statusDestructive)
                                
                                Text(errorMessage)
                                    .font(.subheadline)
                                    .foregroundStyle(.secondary)
                                
                                HStack(spacing: 12) {
                                    Button {
                                        Task {
                                            await viewModel.refresh()
                                        }
                                    } label: {
                                        Label("Refresh", systemImage: "arrow.clockwise")
                                            .font(.caption)
                                            .fontWeight(.semibold)
                                    }
                                    .buttonStyle(.bordered)
                                    .tint(Color.statusDestructive)
                                    .controlSize(.small)
                                    
                                    Button {
                                        appState.logout()
                                    } label: {
                                        Text("Sign Out")
                                            .font(.caption)
                                            .fontWeight(.semibold)
                                    }
                                    .buttonStyle(.borderless)
                                    .tint(.secondary)
                                }
                                .padding(.top, 4)
                            }
                            
                            Spacer()
                        }
                        .padding(16)
                        .background(Color.statusDestructive.opacity(0.06))
                        .liquidGlass(cornerRadius: 16)
                        .padding(.horizontal, 16)
                    }
                    
                    // MARK: - Loading Indicator
                    if viewModel.isLoading && viewModel.overview == nil && viewModel.errorMessage == nil {
                        HStack {
                            Spacer()
                            ProgressView("Loading...")
                                .padding(.vertical, 16)
                            Spacer()
                        }
                    }
                    
                    // MARK: - 1. Net Cash Flow Today / Month Carousel
                    NetCashFlowCarouselView(
                        selectedIndex: $viewModel.selectedCardIndex,
                        todayNet: viewModel.todayNetCashFlow,
                        todayIncome: viewModel.todayIncome,
                        todayExpense: viewModel.todayExpense,
                        yesterdayComparisonString: viewModel.yesterdayComparisonString,
                        yesterdayPercentage: viewModel.yesterdayComparisonPercentage,
                        monthNet: viewModel.monthNetCashFlow,
                        monthIncome: viewModel.monthIncome,
                        monthExpense: viewModel.monthExpense,
                        monthComparisonString: viewModel.monthComparisonString,
                        monthPercentage: viewModel.monthComparisonPercentage
                    )
                    .padding(.horizontal, 16)
                    
                    // MARK: - 2 Quick Action Cards (Upcoming Recurring & Monthly Report)
                    UpcomingAndReportCardsView(
                        upcomingCount: viewModel.upcomingRecurringCount,
                        upcomingAmount: viewModel.upcomingRecurringAmount
                    )
                    .padding(.horizontal, 16)
                    
                    // MARK: - 3. Component Budgets (from Endpoint Report)
                    VStack(alignment: .leading, spacing: 12) {
                        HStack {
                            Text("Budgets")
                                .font(.title3)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                            
                            Spacer()
                            
                            NavigationLink(value: HomeNavigationRoute.categories) {
                                HStack(spacing: 4) {
                                    Text("See More")
                                        .font(.subheadline)
                                        .fontWeight(.medium)
                                    Image(systemName: "chevron.right")
                                        .font(.caption2)
                                }
                                .foregroundStyle(Color.secondary)
                            }
                            .buttonStyle(.plain)
                        }
                        .padding(.horizontal, 16)
                        
                        if viewModel.budgetCategories.isEmpty {
                            // Empty Budget Card (Liquid Glass)
                            VStack(alignment: .leading, spacing: 8) {
                                HStack(spacing: 8) {
                                    Image(systemName: "chart.bar.xaxis")
                                        .foregroundStyle(.secondary)
                                    Text("No Budgets Set")
                                        .font(.subheadline)
                                        .fontWeight(.semibold)
                                }
                                Text("Set category budgets to track and manage your monthly spending.")
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                            .padding(16)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .liquidGlass(cornerRadius: 16)
                            .padding(.horizontal, 16)
                        } else {
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 12) {
                                    ForEach(viewModel.budgetCategories) { category in
                                        BudgetCardView(category: category)
                                    }
                                }
                                .padding(.horizontal, 16)
                            }
                        }
                    }
                    
                    // MARK: - 4. Component List Last Transactions (from Endpoint Overview)
                    LastTransactionsSectionView(
                        dateGroups: viewModel.groupedRecentTransactions,
                        onSelectTransaction: { transaction in
                            viewModel.editingTransaction = transaction
                        }
                    )
                    .padding(.horizontal, 16)
                }
                .padding(.vertical, 16)
                .padding(.bottom, 80) // Clearance for floating liquid glass menubar
                .reportScrollMetrics(coordinateSpace: "HomeScrollSpace")
            }
            .trackScrollVisibility(isHidden: effectiveIsMenuBarHidden, coordinateSpace: "HomeScrollSpace")
            .background {
                LiquidGlassBackdrop()
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .navigationDestination(for: HomeNavigationRoute.self) { route in
                switch route {
                case .recurring:
                    RecurringTransactionsView()
                case .report:
                    ReportView()
                case .categories:
                    CategoryListView()
                case .transactions:
                    TransactionListView()
                }
            }
            .toolbar {
                // MARK: - 5. Notification Button
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        viewModel.isShowingNotificationSheet = true
                    } label: {
                        ZStack(alignment: .topTrailing) {
                            Image(systemName: "bell.fill")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(Color.primary)
                            
                            if viewModel.uncategorizedCount > 0 {
                                Circle()
                                    .fill(Color.statusWarning)
                                    .frame(width: 8, height: 8)
                                    .offset(x: 2, y: -2)
                            }
                        }
                        .frame(width: 36, height: 36)
                        .liquidGlassPill(hasBorder: true, hasShadow: false)
                    }
                }
            }
            .refreshable {
                await viewModel.refresh()
            }
            .sheet(isPresented: $viewModel.isShowingNotificationSheet) {
                UncategorizedTransactionsSheet(
                    uncategorizedTransactions: viewModel.uncategorizedTransactions,
                    categories: viewModel.categories,
                    onSelectTransaction: { tx in
                        viewModel.isShowingNotificationSheet = false
                        viewModel.editingTransaction = tx
                    },
                    onRefresh: {
                        await viewModel.refresh()
                    }
                )
            }
            .sheet(isPresented: $viewModel.isShowingCreateSheet) {
                TransactionFormSheet(
                    categories: viewModel.categories,
                    transaction: nil
                ) {
                    Task {
                        await viewModel.refresh()
                    }
                }
            }
            .sheet(item: $viewModel.editingTransaction) { item in
                TransactionFormSheet(
                    categories: viewModel.categories,
                    transaction: item
                ) {
                    Task {
                        await viewModel.refresh()
                    }
                }
            }
            .task {
                viewModel.onUnauthorized = {
                    appState.logout()
                }
                await viewModel.loadInitialData()
            }
            .onChange(of: isShowingCreateTrigger?.wrappedValue) { _, newValue in
                if newValue == true {
                    viewModel.isShowingCreateSheet = true
                    isShowingCreateTrigger?.wrappedValue = false
                }
            }
        }
    }
}

#Preview {
    HomeDashboardView(viewModel: HomeDashboardViewModel(transactionService: MockTransactionService()))
        .environment(AppState())
}
