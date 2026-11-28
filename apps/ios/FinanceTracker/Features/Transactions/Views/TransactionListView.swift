import SwiftUI

struct TransactionListView: View {
    @State private var viewModel: TransactionListViewModel
    @State private var isButtonHidden = false
    @Namespace private var filterTabAnimation
    
    init(viewModel: TransactionListViewModel = TransactionListViewModel()) {
        _viewModel = State(initialValue: viewModel)
    }
    
    var body: some View {
        ZStack(alignment: .bottomTrailing) {
            ScrollView {
                VStack(spacing: 16) {
                    // MARK: - 1. Search Field
                    searchFieldSection
                    
                    // MARK: - 2. Smooth Tab Bar (All / Income / Expense)
                    smoothFilterTabBar
                    
                    // MARK: - 3. Category Filter Chips (Horizontal Scroll)
                    categoryFilterChipsSection
                    
                    // MARK: - 4. Date Range Filter Card (From & To Dates)
                    dateRangeFilterSection
                    
                    // MARK: - 5. Active Filter Reset Bar (If filtered)
                    if viewModel.isAnyFilterActive {
                        activeFilterResetBar
                    }
                    
                    // MARK: - 6. Transaction List Content
                    transactionsContentSection
                }
                .padding(.vertical, 16)
                .padding(.bottom, 80) // Clearance for floating action button
                .reportScrollMetrics(coordinateSpace: "TransactionScrollSpace")
            }
            .trackScrollVisibility(isHidden: $isButtonHidden, coordinateSpace: "TransactionScrollSpace")
            
            // MARK: - Floating Add Button (Bottom Right)
            FloatingAddButton(
                action: {
                    viewModel.isShowingCreateSheet = true
                },
                accessibilityLabelText: "Create Transaction",
                isHidden: isButtonHidden
            )
            .padding(.trailing, 20)
            .padding(.bottom, 16)
        }
        .background {
            LiquidGlassBackdrop()
        }
        .navigationTitle("All Transactions")
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $viewModel.isShowingCreateSheet) {
            TransactionFormSheet(categories: viewModel.categories) {
                Task { await viewModel.refresh() }
            }
        }
        .sheet(item: $viewModel.editingTransaction) { tx in
            TransactionFormSheet(
                categories: viewModel.categories,
                transaction: tx
            ) {
                Task { await viewModel.refresh() }
            }
        }
        .confirmationDialog(
            "Delete Transaction?",
            isPresented: $viewModel.isShowingDeleteConfirmation,
            titleVisibility: .visible
        ) {
            Button("Delete", role: .destructive) {
                Task { await viewModel.executeDelete() }
            }
            Button("Cancel", role: .cancel) {
                viewModel.transactionToDelete = nil
            }
        } message: {
            if let tx = viewModel.transactionToDelete {
                Text("Are you sure you want to delete '\(tx.description ?? "this transaction")'?")
            }
        }
        .refreshable {
            await viewModel.refresh()
        }
        .task {
            await viewModel.loadInitialData()
        }
    }
    
    // MARK: - 1. Search Field Section
    
    private var searchFieldSection: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)
            
            TextField("Search description or category...", text: $viewModel.searchText)
                .textFieldStyle(.plain)
            
            if !viewModel.searchText.isEmpty {
                Button {
                    viewModel.searchText = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(.secondary)
                }
            }
        }
        .padding(12)
        .liquidGlass(cornerRadius: 14)
        .padding(.horizontal, 16)
    }
    
    // MARK: - 3. Smooth Tab Bar (All / Income / Expense)
    
    private var smoothFilterTabBar: some View {
        HStack(spacing: 4) {
            ForEach(TransactionFilter.allCases) { filter in
                let isSelected = viewModel.selectedFilter == filter
                
                Button {
                    UIImpactFeedbackGenerator(style: .light).impactOccurred()
                    withAnimation(.spring(response: 0.32, dampingFraction: 0.76)) {
                        viewModel.selectedFilter = filter
                    }
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: filter.iconName)
                            .font(.caption)
                            .foregroundStyle(tabIconColor(for: filter, isSelected: isSelected))
                        
                        Text(filter.rawValue)
                            .font(.subheadline)
                            .fontWeight(isSelected ? .bold : .medium)
                            .foregroundStyle(isSelected ? Color.primary : Color.secondary)
                    }
                    .padding(.vertical, 8)
                    .frame(maxWidth: .infinity)
                    .background {
                        if isSelected {
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .fill(.ultraThinMaterial)
                                .shadow(color: Color.black.opacity(0.08), radius: 6, y: 2)
                                .overlay {
                                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                                        .strokeBorder(
                                            LinearGradient(
                                                colors: [Color.white.opacity(0.6), Color.white.opacity(0.15)],
                                                startPoint: .topLeading,
                                                endPoint: .bottomTrailing
                                            ),
                                            lineWidth: 1
                                        )
                                }
                                .matchedGeometryEffect(id: "SMOOTH_FILTER_PILL", in: filterTabAnimation)
                        }
                    }
                }
                .buttonStyle(.plain)
            }
        }
        .padding(4)
        .background(Color.foregroundTertiary.opacity(0.08))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .padding(.horizontal, 16)
    }
    
    private func tabIconColor(for filter: TransactionFilter, isSelected: Bool) -> Color {
        guard isSelected else { return .secondary }
        switch filter {
        case .all: return Color.primary
        case .income: return Color.statusSuccess
        case .expense: return Color.statusDestructive
        }
    }
    
    // MARK: - 4. Category Filter Chips Section
    
    private var categoryFilterChipsSection: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                // All Categories Chip
                categoryChip(
                    title: "All Categories",
                    icon: "square.grid.2x2",
                    isSelected: viewModel.selectedCategoryId == nil
                ) {
                    UIImpactFeedbackGenerator(style: .light).impactOccurred()
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                        viewModel.selectedCategoryId = nil
                    }
                }
                
                // Individual Category Chips
                ForEach(viewModel.categories) { cat in
                    let isSelected = viewModel.selectedCategoryId == cat.id
                    categoryChip(
                        title: cat.name ?? "Category",
                        icon: cat.icon ?? "tag.fill",
                        isSelected: isSelected
                    ) {
                        UIImpactFeedbackGenerator(style: .light).impactOccurred()
                        withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                            viewModel.selectCategory(cat.id)
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 2)
        }
    }
    
    @ViewBuilder
    private func categoryChip(title: String, icon: String, isSelected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.caption2)
                    .foregroundStyle(isSelected ? Color.accentColor : Color.secondary)
                
                Text(title)
                    .font(.caption)
                    .fontWeight(isSelected ? .bold : .medium)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 7)
            .foregroundStyle(isSelected ? Color.primary : Color.secondary)
            .background(
                Capsule()
                    .fill(isSelected ? Color.accentColor.opacity(0.14) : Color.foregroundTertiary.opacity(0.08))
            )
            .overlay(
                Capsule()
                    .strokeBorder(isSelected ? Color.accentColor.opacity(0.4) : Color.clear, lineWidth: 1)
            )
        }
        .buttonStyle(.plain)
    }
    
    // MARK: - 5. Date Range Filter Section (From & To Dates)
    
    private var dateRangeFilterSection: some View {
        VStack(spacing: 12) {
            // Header Row
            HStack {
                Button {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                        viewModel.isShowingDateFilter.toggle()
                    }
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "calendar")
                            .font(.caption)
                            .foregroundStyle(viewModel.isDateFilterActive ? Color.accentColor : Color.secondary)
                        
                        Text("Date Range")
                            .font(.caption)
                            .fontWeight(.semibold)
                            .foregroundStyle(viewModel.isDateFilterActive ? Color.accentColor : Color.secondary)
                            .textCase(.uppercase)
                        
                        Text("•")
                            .foregroundStyle(.tertiary)
                        
                        Text(viewModel.dateRangeSummaryText)
                            .font(.caption2)
                            .fontWeight(.medium)
                            .foregroundStyle(viewModel.isDateFilterActive ? Color.primary : Color.secondary)
                        
                        Image(systemName: viewModel.isShowingDateFilter ? "chevron.up" : "chevron.down")
                            .font(.caption2)
                            .foregroundStyle(.tertiary)
                    }
                }
                .buttonStyle(.plain)
                
                Spacer()
                
                if viewModel.isDateFilterActive {
                    Button {
                        withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                            viewModel.clearDateFilter()
                        }
                    } label: {
                        Text("Reset Date")
                            .font(.caption2)
                            .fontWeight(.semibold)
                            .foregroundStyle(Color.statusDestructive)
                    }
                    .buttonStyle(.plain)
                }
            }
            
            // Expandable Date Pickers and Quick Presets
            if viewModel.isShowingDateFilter {
                VStack(spacing: 12) {
                    Divider()
                        .overlay(Color.borderDefault.opacity(0.2))
                    
                    // Quick Presets
                    HStack(spacing: 6) {
                        ForEach(DateRangePreset.allCases) { preset in
                            let isSelected = viewModel.activeDatePreset == preset && (preset == .allTime ? !viewModel.isDateFilterActive : true)
                            Button {
                                withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                                    viewModel.applyDatePreset(preset)
                                }
                            } label: {
                                Text(preset.rawValue)
                                    .font(.caption2)
                                    .fontWeight(isSelected ? .bold : .medium)
                                    .padding(.horizontal, 10)
                                    .padding(.vertical, 5)
                                    .foregroundStyle(isSelected ? Color.white : Color.secondary)
                                    .background(
                                        Capsule().fill(isSelected ? Color.accentColor : Color.foregroundTertiary.opacity(0.1))
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    
                    // From & To Date Pickers
                    HStack(spacing: 12) {
                        // From Date
                        VStack(alignment: .leading, spacing: 4) {
                            Text("From Date")
                                .font(.caption2)
                                .fontWeight(.medium)
                                .foregroundStyle(.secondary)
                            
                            DatePicker(
                                "",
                                selection: Binding(
                                    get: { viewModel.startDateFilter ?? Calendar.current.date(byAdding: .month, value: -1, to: Date()) ?? Date() },
                                    set: { newDate in
                                        withAnimation {
                                            viewModel.startDateFilter = newDate
                                            viewModel.activeDatePreset = .allTime
                                        }
                                    }
                                ),
                                displayedComponents: .date
                            )
                            .labelsHidden()
                            .datePickerStyle(.compact)
                        }
                        .padding(10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color.foregroundTertiary.opacity(0.06))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        
                        Image(systemName: "arrow.right")
                            .font(.caption)
                            .foregroundStyle(.tertiary)
                        
                        // To Date
                        VStack(alignment: .leading, spacing: 4) {
                            Text("To Date")
                                .font(.caption2)
                                .fontWeight(.medium)
                                .foregroundStyle(.secondary)
                            
                            DatePicker(
                                "",
                                selection: Binding(
                                    get: { viewModel.endDateFilter ?? Date() },
                                    set: { newDate in
                                        withAnimation {
                                            viewModel.endDateFilter = newDate
                                            viewModel.activeDatePreset = .allTime
                                        }
                                    }
                                ),
                                displayedComponents: .date
                            )
                            .labelsHidden()
                            .datePickerStyle(.compact)
                        }
                        .padding(10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color.foregroundTertiary.opacity(0.06))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .padding(14)
        .liquidGlass(cornerRadius: 18)
        .padding(.horizontal, 16)
    }
    
    // MARK: - 6. Active Filter Reset Bar
    
    private var activeFilterResetBar: some View {
        HStack(spacing: 8) {
            Image(systemName: "line.3.horizontal.decrease.circle.fill")
                .font(.caption)
                .foregroundStyle(Color.accentColor)
            
            if viewModel.isFilterLoading {
                ProgressView()
                    .scaleEffect(0.7)
                Text("Filtering...")
                    .font(.caption2)
                    .fontWeight(.medium)
                    .foregroundStyle(Color.secondary)
            } else if let total = viewModel.totalItemsCount, total > viewModel.filteredTransactions.count {
                Text("Showing \(viewModel.filteredTransactions.count) of \(total) transactions")
                    .font(.caption2)
                    .fontWeight(.medium)
                    .foregroundStyle(Color.primary)
            } else {
                Text("Filtered: \(viewModel.filteredTransactions.count) transactions")
                    .font(.caption2)
                    .fontWeight(.medium)
                    .foregroundStyle(Color.primary)
            }
            
            Spacer()
            
            Button {
                withAnimation(.spring(response: 0.3, dampingFraction: 0.75)) {
                    viewModel.resetAllFilters()
                }
            } label: {
                Text("Clear All")
                    .font(.caption2)
                    .fontWeight(.bold)
                    .foregroundStyle(Color.accentColor)
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 8)
        .background(Color.accentColor.opacity(0.08))
        .clipShape(Capsule())
        .padding(.horizontal, 16)
    }
    
    // MARK: - 7. Transactions Content Section
    
    @ViewBuilder
    private var transactionsContentSection: some View {
        if (viewModel.isLoading || viewModel.isFilterLoading) && viewModel.transactions.isEmpty {
            VStack(spacing: 12) {
                ProgressView()
                Text(viewModel.isFilterLoading ? "Filtering transactions..." : "Loading transactions...")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .padding(.vertical, 40)
        } else if viewModel.filteredTransactions.isEmpty {
            VStack(spacing: 8) {
                Image(systemName: "tray.fill")
                    .font(.largeTitle)
                    .foregroundStyle(.secondary)
                Text("No Transactions Found")
                    .font(.subheadline)
                    .fontWeight(.semibold)
                Text(viewModel.isAnyFilterActive ? "Try adjusting your filters or date range." : "No transactions found.")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                
                if viewModel.isAnyFilterActive {
                    Button {
                        withAnimation {
                            viewModel.resetAllFilters()
                        }
                    } label: {
                        Text("Reset Filters")
                            .font(.caption)
                            .fontWeight(.semibold)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(Color.accentColor.opacity(0.12))
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                    .padding(.top, 6)
                }
            }
            .frame(maxWidth: .infinity)
            .padding(32)
            .liquidGlass(cornerRadius: 20)
            .padding(.horizontal, 16)
        } else {
            // Grouped Transactions by Date
            LazyVStack(spacing: 16) {
                ForEach(viewModel.groupedTransactions) { group in
                    VStack(alignment: .leading, spacing: 8) {
                        HStack(spacing: 6) {
                            Image(systemName: "calendar")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                            Text(group.formattedDate)
                                .font(.subheadline)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.primary)
                            
                            Spacer()
                            
                            Text("\(group.transactions.count) \(group.transactions.count == 1 ? "item" : "items")")
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                        }
                        .padding(.horizontal, 20)
                        
                        VStack(spacing: 1) {
                            ForEach(group.transactions) { tx in
                                transactionRow(tx: tx)
                                    .onAppear {
                                        Task {
                                            await viewModel.loadNextPageIfNeeded(currentItem: tx)
                                        }
                                    }
                                
                                if tx.id != group.transactions.last?.id {
                                    Divider()
                                        .padding(.leading, 68)
                                        .overlay(Color.borderDefault.opacity(0.3))
                                }
                            }
                        }
                        .liquidGlass(cornerRadius: 20)
                        .padding(.horizontal, 16)
                    }
                }
                
                if viewModel.isLoadingNextPage {
                    ProgressView()
                        .padding(.vertical, 16)
                }
            }
        }
    }
    
    // MARK: - Transaction Row
    
    @ViewBuilder
    private func transactionRow(tx: TransactionResponse) -> some View {
        Button {
            viewModel.editingTransaction = tx
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(tx.isIncome ? Color.statusSuccess.opacity(0.12) : Color.accentColor.opacity(0.12))
                        .frame(width: 40, height: 40)
                    
                    Image(systemName: tx.category?.icon ?? (tx.isIncome ? "arrow.down.left" : "arrow.up.right"))
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(tx.isIncome ? Color.statusSuccess : Color.accentColor)
                }
                
                VStack(alignment: .leading, spacing: 3) {
                    Text(tx.description ?? "Untitled")
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                        .lineLimit(1)
                    
                    HStack(spacing: 4) {
                        Text(tx.category?.name ?? "Uncategorized")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                        
                        if let rec = tx.recurring {
                            Text("•")
                                .font(.caption2)
                                .foregroundStyle(.tertiary)
                            Text(rec.name ?? "Recurring")
                                .font(.caption2)
                                .foregroundStyle(Color.purple)
                        }
                    }
                }
                
                Spacer()
                
                Text(tx.displayAmount)
                    .font(.subheadline)
                    .fontWeight(.bold)
                    .foregroundStyle(tx.isIncome ? Color.statusSuccess : Color.primary)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .contextMenu {
            Button {
                viewModel.editingTransaction = tx
            } label: {
                Label("Edit", systemImage: "pencil")
            }
            
            Button(role: .destructive) {
                viewModel.confirmDelete(transaction: tx)
            } label: {
                Label("Delete", systemImage: "trash")
            }
        }
    }
}

#Preview {
    NavigationStack {
        TransactionListView()
    }
}
