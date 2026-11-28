import SwiftUI
import Charts

struct ReportView: View {
    @State private var viewModel = ReportViewModel()
    @Namespace private var chartTabAnimation
    @State private var selectedChartItem: TransactionChartResponse? = nil
    @State private var selectedXLabel: String? = nil
    
    var body: some View {
        ScrollViewReader { scrollProxy in
            ScrollView {
                VStack(spacing: 20) {
                    // MARK: - Month Selector Header
                    monthSelectorHeader
                    
                    if viewModel.isLoading && viewModel.report == nil {
                        VStack(spacing: 12) {
                            ProgressView()
                            Text("Loading monthly report...")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                        .padding(.vertical, 40)
                    } else {
                        // MARK: - 1. Cash Flow Summary Card
                        cashFlowSummaryCard
                            .id("summaryCard")
                        
                        // MARK: - 2. Budget Usage Component (Requirement 1)
                        budgetUsageCard
                            .id("budgetUsageCard")
                        
                        // MARK: - 3. Recurring in Month Component (Requirement 2)
                        recurringInMonthCard
                            .id("recurringInMonthCard")
                        
                        // MARK: - 4. Income & Expense Trend Chart with Daily/Weekly/Monthly Filter (Requirement 3)
                        incomeExpenseTrendChartCard
                            .id("trendChartCard")
                        
                        // MARK: - 5. Category Spending Pie Chart (Requirement 4)
                        categorySpendingPieChartCard
                            .id("pieChartCard")
                        
                        // MARK: - 6. Daily Cash Flow Calendar View (Requirement 5)
                        dailyCashFlowCalendarCard
                            .id("calendarCard")
                        
                        // MARK: - 7. Biggest Transactions Section
                        biggestTransactionsSection
                            .id("biggestTransactionsCard")
                    }
                }
                .padding(.vertical, 16)
                .padding(.bottom, 40)
            }
            .background {
                LiquidGlassBackdrop()
            }
            .navigationTitle("Monthly Report")
            .navigationBarTitleDisplayMode(.inline)
            .refreshable {
                await viewModel.refresh()
            }
            .task {
                await viewModel.loadInitialData()
                #if DEBUG
                if ProcessInfo.processInfo.arguments.contains("-ChartWeekly") {
                    await viewModel.setGroupBy(.weekly)
                } else if ProcessInfo.processInfo.arguments.contains("-ChartMonthly") {
                    await viewModel.setGroupBy(.monthly)
                }
                
                if ProcessInfo.processInfo.arguments.contains("-ScrollToCharts") {
                    try? await Task.sleep(nanoseconds: 300_000_000)
                    withAnimation {
                        scrollProxy.scrollTo("trendChartCard", anchor: .top)
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScrollToCalendar") {
                    try? await Task.sleep(nanoseconds: 300_000_000)
                    withAnimation {
                        scrollProxy.scrollTo("calendarCard", anchor: .top)
                    }
                }
                #endif
            }
        }
    }
    
    // MARK: - Month Selector Header
    
    private var monthSelectorHeader: some View {
        HStack {
            Button {
                Task { await viewModel.previousMonth() }
            } label: {
                Image(systemName: "chevron.left")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(Color.primary)
                    .frame(width: 36, height: 36)
                    .liquidGlass(cornerRadius: 18)
            }
            .buttonStyle(.plain)
            
            Spacer()
            
            HStack(spacing: 6) {
                Image(systemName: "calendar")
                    .font(.subheadline)
                    .foregroundStyle(Color.accentColor)
                
                Text(viewModel.formattedPeriod)
                    .font(.headline)
                    .fontWeight(.bold)
                    .foregroundStyle(Color.primary)
            }
            
            Spacer()
            
            Button {
                Task { await viewModel.nextMonth() }
            } label: {
                Image(systemName: "chevron.right")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(Color.primary)
                    .frame(width: 36, height: 36)
                    .liquidGlass(cornerRadius: 18)
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 16)
    }
    
    // MARK: - 1. Cash Flow Summary Card
    
    private var cashFlowSummaryCard: some View {
        VStack(spacing: 16) {
            VStack(spacing: 4) {
                Text("Net Cash Flow")
                    .font(.caption)
                    .fontWeight(.medium)
                    .foregroundStyle(.secondary)
                    .textCase(.uppercase)
                
                Text(CurrencyFormatter.formatIDR(viewModel.totalNet))
                    .font(.system(size: 28, weight: .bold, design: .rounded))
                    .foregroundStyle(viewModel.totalNet >= 0 ? Color.statusSuccess : Color.statusDestructive)
                    .contentTransition(.numericText())
                
                if let netPct = viewModel.report?.comparison?.netGrowthPercentage {
                    let sign = netPct > 0 ? "+" : ""
                    Text("\(sign)\(String(format: "%.0f", netPct))% vs last month")
                        .font(.caption2)
                        .fontWeight(.semibold)
                        .foregroundStyle(netPct >= 0 ? Color.statusSuccess : Color.statusDestructive)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 2)
                        .background((netPct >= 0 ? Color.statusSuccess : Color.statusDestructive).opacity(0.12))
                        .clipShape(Capsule())
                }
            }
            
            Divider()
                .overlay(Color.borderDefault.opacity(0.3))
            
            HStack(spacing: 16) {
                // Total Income
                VStack(alignment: .leading, spacing: 4) {
                    HStack(spacing: 4) {
                        Image(systemName: "arrow.down.left")
                            .font(.caption2)
                            .foregroundStyle(Color.statusSuccess)
                        Text("Income")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                    Text(CurrencyFormatter.formatIDR(viewModel.totalIncome))
                        .font(.system(.subheadline, design: .rounded))
                        .fontWeight(.bold)
                        .foregroundStyle(Color.primary)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                
                // Total Expense
                VStack(alignment: .trailing, spacing: 4) {
                    HStack(spacing: 4) {
                        Text("Expense")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                        Image(systemName: "arrow.up.right")
                            .font(.caption2)
                            .foregroundStyle(Color.statusDestructive)
                    }
                    Text(CurrencyFormatter.formatIDR(viewModel.totalExpense))
                        .font(.system(.subheadline, design: .rounded))
                        .fontWeight(.bold)
                        .foregroundStyle(Color.primary)
                }
                .frame(maxWidth: .infinity, alignment: .trailing)
            }
        }
        .padding(18)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    // MARK: - 2. Budget Usage Component (Requirement 1)
    
    private var budgetUsageCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Monthly Budget Usage")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                    
                    if viewModel.totalBudget > 0 {
                        Text("\(CurrencyFormatter.formatIDR(viewModel.totalBudgetUsed)) of \(CurrencyFormatter.formatIDR(viewModel.totalBudget))")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                
                Spacer()
                
                if viewModel.totalBudget > 0 {
                    let pct = Int(viewModel.totalBudgetUsagePercentage)
                    Text("\(pct)%")
                        .font(.caption)
                        .fontWeight(.bold)
                        .foregroundStyle(budgetStatusColor(ratio: viewModel.totalBudgetUsageRatio))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 3)
                        .background(budgetStatusColor(ratio: viewModel.totalBudgetUsageRatio).opacity(0.12))
                        .clipShape(Capsule())
                }
            }
            
            if viewModel.budgetCategories.isEmpty {
                VStack(spacing: 8) {
                    HStack(spacing: 8) {
                        Image(systemName: "chart.bar.xaxis")
                            .foregroundStyle(.secondary)
                        Text("No Category Budgets Set")
                            .font(.subheadline)
                            .fontWeight(.medium)
                    }
                    Text("Set budgets for categories to monitor monthly spending targets here.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity, alignment: .center)
                .padding(.vertical, 12)
            } else {
                // Overall Progress Bar
                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule()
                            .fill(Color.foregroundTertiary.opacity(0.14))
                            .frame(height: 8)
                        
                        Capsule()
                            .fill(budgetStatusColor(ratio: viewModel.totalBudgetUsageRatio))
                            .frame(width: max(0, min(geo.size.width, geo.size.width * CGFloat(viewModel.totalBudgetUsageRatio))), height: 8)
                    }
                }
                .frame(height: 8)
                
                HStack {
                    Text("Remaining")
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                    Text(CurrencyFormatter.formatIDR(viewModel.totalBudgetRemaining))
                        .font(.caption2)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                    
                    Spacer()
                    
                    Text("\(viewModel.budgetCategories.count) Budgeted \(viewModel.budgetCategories.count == 1 ? "Category" : "Categories")")
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                }
                
                Divider()
                    .overlay(Color.borderDefault.opacity(0.3))
                    .padding(.vertical, 2)
                
                // Horizontal scrolling category budget cards
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(viewModel.budgetCategories) { cat in
                            categoryBudgetMiniCard(category: cat)
                        }
                    }
                    .padding(.vertical, 2)
                }
            }
        }
        .padding(16)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    @ViewBuilder
    private func categoryBudgetMiniCard(category: TransactionCategoryResponse) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 6) {
                Image(systemName: category.icon ?? "tag.fill")
                    .font(.caption2)
                    .foregroundStyle(Color.accentColor)
                
                Text(category.name ?? "Category")
                    .font(.caption)
                    .fontWeight(.medium)
                    .foregroundStyle(Color.primary)
                    .lineLimit(1)
                
                Spacer()
                
                let pct = Int(category.budgetUsagePercentage)
                Text("\(pct)%")
                    .font(.caption2)
                    .fontWeight(.bold)
                    .foregroundStyle(budgetStatusColor(ratio: category.budgetUsageRatio))
            }
            
            // Progress Bar
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.foregroundTertiary.opacity(0.12))
                        .frame(height: 5)
                    
                    Capsule()
                        .fill(budgetStatusColor(ratio: category.budgetUsageRatio))
                        .frame(width: max(0, min(geo.size.width, geo.size.width * CGFloat(category.budgetUsageRatio))), height: 5)
                }
            }
            .frame(height: 5)
            
            HStack {
                Text(CurrencyFormatter.formatIDR(category.usedBudgetDecimal))
                    .font(.caption2)
                    .fontWeight(.semibold)
                    .foregroundStyle(Color.primary)
                
                Spacer()
                
                Text("/ \(CurrencyFormatter.formatIDR(category.budgetDecimal))")
                    .font(.caption2)
                    .foregroundStyle(.secondary)
            }
        }
        .padding(12)
        .frame(width: 200)
        .liquidGlass(cornerRadius: 14)
    }
    
    private func budgetStatusColor(ratio: Double) -> Color {
        if ratio > 1.0 {
            return Color.statusDestructive
        } else if ratio >= 0.8 {
            return Color.statusWarning
        } else {
            return Color.statusSuccess
        }
    }
    
    // MARK: - 3. Recurring in Month Component (Requirement 2)
    
    private var recurringInMonthCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Recurring in \(viewModel.formattedPeriod)")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                    
                    let count = viewModel.existingRecurringOccurrences.count
                    Text("\(count) Recurring • Total: \(CurrencyFormatter.formatIDR(viewModel.totalExistingRecurringAmount))")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                
                Spacer()
                
                ZStack {
                    Circle()
                        .fill(Color.foregroundTertiary.opacity(0.12))
                        .frame(width: 36, height: 36)
                    
                    Image(systemName: "repeat.circle.fill")
                        .font(.system(size: 16))
                        .foregroundStyle(Color.accentColor)
                }
            }
            
            if viewModel.existingRecurringOccurrences.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "calendar.badge.clock")
                        .font(.title2)
                        .foregroundStyle(.secondary)
                    Text("No recurring transactions executed in this month")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity, alignment: .center)
                .padding(.vertical, 16)
            } else {
                VStack(spacing: 8) {
                    ForEach(viewModel.existingRecurringOccurrences) { occ in
                        let name = viewModel.recurringName(for: occ)
                        HStack(spacing: 12) {
                            ZStack {
                                Circle()
                                    .fill(Color.foregroundTertiary.opacity(0.10))
                                    .frame(width: 38, height: 38)
                                
                                Image(systemName: occ.category?.icon ?? "repeat")
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(Color.accentColor)
                            }
                            
                            VStack(alignment: .leading, spacing: 3) {
                                // Recurring name instead of transaction description
                                Text(name)
                                    .font(.subheadline)
                                    .fontWeight(.semibold)
                                    .foregroundStyle(Color.primary)
                                    .lineLimit(2)
                                
                                // Transaction date
                                if let dateStr = occ.date {
                                    Text(DateUtils.formatDisplay(dateStr))
                                        .font(.caption2)
                                        .foregroundStyle(.secondary)
                                }
                            }
                            
                            Spacer()
                            
                            // Transaction amount
                            Text(CurrencyFormatter.formatIDR(CurrencyFormatter.parse(occ.amount)))
                                .font(.system(.subheadline, design: .rounded))
                                .fontWeight(.bold)
                                .foregroundStyle(Color.statusDestructive)
                        }
                        .padding(12)
                        .liquidGlass(cornerRadius: 14)
                    }
                }
            }
        }
        .padding(16)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    // MARK: - 4. Income & Expense Trend Chart with Daily/Weekly/Monthly Filter (Requirement 3)

    private func displayXLabel(_ label: String, groupBy: ChartGroupBy) -> String {
        switch groupBy {
        case .daily:
            let parts = label.split(separator: " ")
            if parts.count >= 2, let day = Int(parts[0]) {
                return "\(day) \(parts[1])"
            }
            return label
        case .weekly:
            if let wMatch = label.range(of: "W\\d+", options: .regularExpression) {
                return String(label[wMatch])
            }
            if label.lowercased().contains("minggu") {
                return label.replacingOccurrences(of: "Minggu ", with: "W", options: .caseInsensitive)
                    .replacingOccurrences(of: "Minggu", with: "W", options: .caseInsensitive)
            }
            let parts = label.split(separator: " ")
            return parts.first.map(String.init) ?? label
        case .monthly:
            let parts = label.split(separator: " ")
            return parts.first.map(String.init) ?? label
        }
    }

    private var incomeExpenseTrendChartCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            // Header with title & Apple standard segmented picker
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    Text("Income & Expense Trend")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)

                    Spacer()

                    if viewModel.isChartLoading {
                        ProgressView()
                            .controlSize(.small)
                    }
                }

                // Native Apple Segmented Control
                Picker("Period Grouping", selection: Binding(
                    get: { viewModel.selectedGroupBy },
                    set: { newGroup in
                        selectedChartItem = nil
                        selectedXLabel = nil
                        Task { await viewModel.setGroupBy(newGroup) }
                    }
                )) {
                    ForEach(ChartGroupBy.allCases) { group in
                        Text(group.title).tag(group)
                    }
                }
                .pickerStyle(.segmented)
            }

            // Interactive Indicator Header Box
            VStack(spacing: 8) {
                if let sel = selectedChartItem {
                    HStack {
                        HStack(spacing: 5) {
                            Image(systemName: "calendar")
                                .font(.caption2)
                                .foregroundStyle(Color.accentColor)
                            Text(sel.label ?? sel.date ?? "")
                                .font(.caption)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.primary)
                        }

                        Spacer()

                        Button {
                            withAnimation(.spring(response: 0.25)) {
                                selectedChartItem = nil
                                selectedXLabel = nil
                            }
                        } label: {
                            Text("Show Total")
                                .font(.caption2)
                                .fontWeight(.medium)
                                .foregroundStyle(Color.accentColor)
                        }
                    }
                    .padding(.horizontal, 2)
                }

                HStack(spacing: 8) {
                    // Income Metric Box
                    VStack(alignment: .leading, spacing: 3) {
                        HStack(spacing: 4) {
                            Circle()
                                .fill(Color.statusSuccess)
                                .frame(width: 7, height: 7)
                            Text("Income")
                                .font(.system(size: 11, weight: .medium))
                                .foregroundStyle(.secondary)
                        }
                        let inc = selectedChartItem?.income ?? viewModel.chartTotalIncome
                        Text(CurrencyFormatter.formatIDR(inc))
                            .font(.system(.subheadline, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(Color.statusSuccess)
                            .lineLimit(1)
                            .minimumScaleFactor(0.70)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(10)
                    .background(Color.statusSuccess.opacity(0.08))
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

                    // Expense Metric Box
                    VStack(alignment: .leading, spacing: 3) {
                        HStack(spacing: 4) {
                            Circle()
                                .fill(Color.statusDestructive)
                                .frame(width: 7, height: 7)
                            Text("Expense")
                                .font(.system(size: 11, weight: .medium))
                                .foregroundStyle(.secondary)
                        }
                        let exp = selectedChartItem?.expense ?? viewModel.chartTotalExpense
                        Text(CurrencyFormatter.formatIDR(exp))
                            .font(.system(.subheadline, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(Color.statusDestructive)
                            .lineLimit(1)
                            .minimumScaleFactor(0.70)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(10)
                    .background(Color.statusDestructive.opacity(0.08))
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

                    // Net Metric Box
                    VStack(alignment: .leading, spacing: 3) {
                        HStack(spacing: 4) {
                            Circle()
                                .fill(Color.accentColor)
                                .frame(width: 7, height: 7)
                            Text("Net")
                                .font(.system(size: 11, weight: .medium))
                                .foregroundStyle(.secondary)
                        }
                        let net = selectedChartItem?.net ?? viewModel.chartTotalNet
                        Text(CurrencyFormatter.formatSignedIDR(net))
                            .font(.system(.subheadline, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(net >= 0 ? Color.statusSuccess : Color.statusDestructive)
                            .lineLimit(1)
                            .minimumScaleFactor(0.70)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(10)
                    .background(Color.foregroundTertiary.opacity(0.08))
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                }
            }

            // Filled multiple line chart with horizontal scroll when items exceed comfortable width
            if viewModel.chartItems.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "chart.xyaxis.line")
                        .font(.title2)
                        .foregroundStyle(.secondary)
                    Text("No trend data available for this filter.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 220)
            } else {
                let items = viewModel.chartItems
                let isScrollable = items.count > 7

                VStack(spacing: 6) {
                    if isScrollable {
                        HStack(spacing: 4) {
                            Image(systemName: "arrow.left.and.right")
                                .font(.system(size: 10))
                            Text("Swipe horizontally for all \(items.count) entries")
                                .font(.system(size: 11))
                        }
                        .foregroundStyle(.secondary)
                        .frame(maxWidth: .infinity, alignment: .trailing)
                        .padding(.horizontal, 4)
                    }

                    trendChart(items: items, isScrollable: isScrollable)
                        .frame(height: 220)
                        .padding(.top, 4)
                }
            }
        }
        .padding(16)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }

    @ViewBuilder
    private func trendChart(items: [TransactionChartResponse], isScrollable: Bool) -> some View {
        let chart = Chart {
            // ── Income series (Filled area + Line + Points) ──
            ForEach(items) { item in
                let label = item.label ?? item.date ?? ""
                let isSelected = selectedChartItem?.id == item.id
                let incomeVal = item.income ?? 0

                AreaMark(
                    x: .value("Period", label),
                    yStart: .value("Base", Decimal(0)),
                    yEnd: .value("Income", incomeVal),
                    series: .value("Type", "Income")
                )
                .foregroundStyle(
                    LinearGradient(
                        colors: [Color.statusSuccess.opacity(0.28), Color.statusSuccess.opacity(0.02)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .interpolationMethod(.monotone)

                LineMark(
                    x: .value("Period", label),
                    y: .value("Income", incomeVal),
                    series: .value("Type", "Income")
                )
                .foregroundStyle(Color.statusSuccess)
                .lineStyle(StrokeStyle(lineWidth: 2.5, lineCap: .round, lineJoin: .round))
                .interpolationMethod(.monotone)

                PointMark(
                    x: .value("Period", label),
                    y: .value("Income", incomeVal)
                )
                .foregroundStyle(Color.statusSuccess)
                .symbolSize(isSelected ? 75 : 24)
            }

            // ── Expense series (Filled area + Line + Points) ──
            ForEach(items) { item in
                let label = item.label ?? item.date ?? ""
                let isSelected = selectedChartItem?.id == item.id
                let expenseVal = item.expense ?? 0

                AreaMark(
                    x: .value("Period", label),
                    yStart: .value("Base", Decimal(0)),
                    yEnd: .value("Expense", expenseVal),
                    series: .value("Type", "Expense")
                )
                .foregroundStyle(
                    LinearGradient(
                        colors: [Color.statusDestructive.opacity(0.24), Color.statusDestructive.opacity(0.02)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .interpolationMethod(.monotone)

                LineMark(
                    x: .value("Period", label),
                    y: .value("Expense", expenseVal),
                    series: .value("Type", "Expense")
                )
                .foregroundStyle(Color.statusDestructive)
                .lineStyle(StrokeStyle(lineWidth: 2.5, lineCap: .round, lineJoin: .round))
                .interpolationMethod(.monotone)

                PointMark(
                    x: .value("Period", label),
                    y: .value("Expense", expenseVal)
                )
                .foregroundStyle(Color.statusDestructive)
                .symbolSize(isSelected ? 75 : 24)
            }

            // ── Scrubber vertical rule line ──
            if let selected = selectedChartItem {
                let label = selected.label ?? selected.date ?? ""
                RuleMark(x: .value("Selected", label))
                    .foregroundStyle(Color.secondary.opacity(0.40))
                    .lineStyle(StrokeStyle(lineWidth: 1.5, dash: [4, 4]))
            }
        }
        .chartLegend(.hidden)
        .chartXSelection(value: $selectedXLabel)
        .onChange(of: selectedXLabel) { _, newLabel in
            if let label = newLabel {
                selectedChartItem = items.first(where: { ($0.label ?? $0.date) == label })
            }
        }
        .chartXAxis {
            AxisMarks { value in
                if let label = value.as(String.self) {
                    AxisGridLine(stroke: StrokeStyle(lineWidth: 0.5, dash: [4, 4]))
                        .foregroundStyle(Color.foregroundTertiary.opacity(0.12))
                    AxisTick()
                        .foregroundStyle(Color.foregroundTertiary.opacity(0.25))
                    AxisValueLabel {
                        Text(displayXLabel(label, groupBy: viewModel.selectedGroupBy))
                            .font(.caption2)
                            .foregroundStyle(Color.secondary)
                            .fixedSize()
                    }
                }
            }
        }
        .chartYAxis {
            AxisMarks(position: .leading) { value in
                AxisGridLine(stroke: StrokeStyle(lineWidth: 0.5, dash: [4, 4]))
                    .foregroundStyle(Color.foregroundTertiary.opacity(0.12))
                AxisTick()
                    .foregroundStyle(Color.foregroundTertiary.opacity(0.20))
                AxisValueLabel {
                    if let decimalVal = value.as(Decimal.self) {
                        Text(CurrencyFormatter.formatCompact(decimalVal))
                            .font(.caption2)
                            .foregroundStyle(Color.secondary)
                    }
                }
            }
        }

        Group {
            if isScrollable {
                chart
                    .chartScrollableAxes(.horizontal)
                    .chartXVisibleDomain(length: 6)
            } else {
                chart
            }
        }
    }
    
    // MARK: - 5. Category Spending Pie Chart (Requirement 4)
    
    private var categorySpendingPieChartCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("Spending by Category")
                .font(.headline)
                .fontWeight(.semibold)
                .foregroundStyle(Color.primary)
            
            let slices = viewModel.categorySlices
            if slices.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "chart.pie")
                        .font(.title2)
                        .foregroundStyle(.secondary)
                    Text("No category spending recorded for this month.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 24)
            } else {
                // Interactive Donut / Pie Chart
                ZStack {
                    Chart(slices) { slice in
                        SectorMark(
                            angle: .value("Amount", slice.amount),
                            innerRadius: .ratio(0.60),
                            angularInset: 2.0
                        )
                        .foregroundStyle(slice.color)
                        .cornerRadius(4)
                    }
                    .frame(height: 220)
                    
                    // Donut center display
                    VStack(spacing: 2) {
                        Text("Total Spent")
                            .font(.caption2)
                            .fontWeight(.medium)
                            .foregroundStyle(.secondary)
                            .textCase(.uppercase)
                        
                        Text(CurrencyFormatter.formatIDR(viewModel.totalExpense))
                            .font(.system(.subheadline, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(Color.primary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: 120)
                }
                .padding(.vertical, 8)
                
                Divider()
                    .overlay(Color.borderDefault.opacity(0.3))
                
                // Color Legend with percentage and IDR amount
                VStack(spacing: 10) {
                    ForEach(slices) { slice in
                        HStack(spacing: 10) {
                            Circle()
                                .fill(slice.color)
                                .frame(width: 10, height: 10)
                            
                            if let icon = slice.icon {
                                Image(systemName: icon)
                                    .font(.caption2)
                                    .foregroundStyle(Color.secondary)
                            }
                            
                            Text(slice.name)
                                .font(.subheadline)
                                .fontWeight(.medium)
                                .foregroundStyle(Color.primary)
                            
                            Spacer()
                            
                            Text("\(String(format: "%.1f", slice.percentage))%")
                                .font(.caption)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.secondary)
                                .frame(width: 46, alignment: .trailing)
                            
                            Text(CurrencyFormatter.formatIDR(slice.amount))
                                .font(.subheadline)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                                .frame(minWidth: 90, alignment: .trailing)
                        }
                    }
                }
            }
        }
        .padding(16)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    // MARK: - 6. Daily Cash Flow Calendar View (Requirement 5)
    
    private var dailyCashFlowCalendarCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Daily Cash Flow Calendar")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                    
                    Text("Tap a date to inspect income, expense, and net cashflow.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                
                Spacer()
                
                Image(systemName: "calendar.day.timeline.leading")
                    .font(.title3)
                    .foregroundStyle(Color.accentColor)
            }
            
            // Weekday Headers (Mon - Sun)
            HStack {
                ForEach(["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"], id: \.self) { day in
                    Text(day)
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(.secondary)
                        .frame(maxWidth: .infinity)
                }
            }
            .padding(.horizontal, 2)
            
            // Calendar Grid
            let days = viewModel.calendarDays
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 7), spacing: 6) {
                ForEach(days) { day in
                    calendarDayCell(day: day)
                }
            }
            
            // Selected Day Inspection Section
            if let selectedDay = viewModel.selectedCalendarDay {
                Divider()
                    .overlay(Color.borderDefault.opacity(0.3))
                    .padding(.vertical, 2)
                
                selectedDayInspectionCard(day: selectedDay)
            }
        }
        .padding(16)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    @ViewBuilder
    private func calendarDayCell(day: DailyCashFlowCalendarDay) -> some View {
        let isSelected = viewModel.selectedCalendarDay?.id == day.id && day.isCurrentMonth
        
        Button {
            viewModel.selectCalendarDay(day)
        } label: {
            VStack(spacing: 3) {
                Text("\(day.day)")
                    .font(.system(size: 13, weight: isSelected ? .bold : (day.hasActivity ? .semibold : .regular)))
                    .foregroundStyle(
                        !day.isCurrentMonth
                            ? Color.secondary.opacity(0.35)
                            : (isSelected ? Color.white : Color.primary)
                    )
                
                // Indicators for cashflow
                HStack(spacing: 2) {
                    if day.isCurrentMonth && day.hasActivity {
                        if day.income > 0 {
                            Circle()
                                .fill(isSelected ? Color.white : Color.statusSuccess)
                                .frame(width: 4, height: 4)
                        }
                        if day.expense > 0 {
                            Circle()
                                .fill(isSelected ? Color.white : Color.statusDestructive)
                                .frame(width: 4, height: 4)
                        }
                    } else {
                        Circle()
                            .fill(Color.clear)
                            .frame(width: 4, height: 4)
                    }
                }
            }
            .frame(height: 42)
            .frame(maxWidth: .infinity)
            .background {
                if isSelected {
                    Capsule()
                        .fill(Color.accentColor)
                        .shadow(color: Color.accentColor.opacity(0.35), radius: 4, x: 0, y: 2)
                } else if day.isCurrentMonth && day.hasActivity {
                    Capsule()
                        .fill(Color.foregroundTertiary.opacity(0.06))
                        .overlay {
                            Capsule()
                                .strokeBorder(Color.foregroundTertiary.opacity(0.12), lineWidth: 0.8)
                        }
                }
            }
        }
        .buttonStyle(.plain)
        .disabled(!day.isCurrentMonth)
    }
    
    @ViewBuilder
    private func selectedDayInspectionCard(day: DailyCashFlowCalendarDay) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text(formatSelectedDateTitle(day.dateString))
                    .font(.subheadline)
                    .fontWeight(.bold)
                    .foregroundStyle(Color.primary)
                
                Spacer()
                
                if day.hasActivity {
                    Text(day.net >= 0 ? "Surplus" : "Deficit")
                        .font(.caption2)
                        .fontWeight(.bold)
                        .foregroundStyle(day.net >= 0 ? Color.statusSuccess : Color.statusDestructive)
                        .padding(.horizontal, 7)
                        .padding(.vertical, 2)
                        .background((day.net >= 0 ? Color.statusSuccess : Color.statusDestructive).opacity(0.12))
                        .clipShape(Capsule())
                }
            }
            
            if !day.hasActivity {
                Text("No cash flow activity recorded on this day.")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.vertical, 4)
            } else {
                HStack(spacing: 12) {
                    // Income
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Income")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                        Text(day.income > 0 ? "+\(CurrencyFormatter.formatIDR(day.income))" : "Rp 0")
                            .font(.system(.caption, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(Color.statusSuccess)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    
                    // Expense
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Expense")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                        Text(day.expense > 0 ? "-\(CurrencyFormatter.formatIDR(day.expense))" : "Rp 0")
                            .font(.system(.caption, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(Color.statusDestructive)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    
                    // Net
                    VStack(alignment: .trailing, spacing: 2) {
                        Text("Net Cash Flow")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                        let sign = day.net > 0 ? "+" : (day.net < 0 ? "-" : "")
                        let absVal = abs(day.net)
                        Text("\(sign)\(CurrencyFormatter.formatIDR(absVal))")
                            .font(.system(.caption, design: .rounded))
                            .fontWeight(.bold)
                            .foregroundStyle(day.net >= 0 ? Color.statusSuccess : Color.statusDestructive)
                    }
                    .frame(maxWidth: .infinity, alignment: .trailing)
                }
                .padding(10)
                .liquidGlass(cornerRadius: 12)
            }
        }
        .padding(12)
        .background(Color.foregroundTertiary.opacity(0.04))
        .clipShape(RoundedRectangle(cornerRadius: 14))
    }
    
    // MARK: - 7. Biggest Transactions Section
    
    @ViewBuilder
    private var biggestTransactionsSection: some View {
        let biggest = viewModel.report?.biggestTransactions ?? []
        if !biggest.isEmpty {
            VStack(alignment: .leading, spacing: 10) {
                Text("Biggest Transactions")
                    .font(.headline)
                    .fontWeight(.semibold)
                    .foregroundStyle(Color.primary)
                    .padding(.horizontal, 16)
                
                VStack(spacing: 1) {
                    ForEach(biggest) { tx in
                        TransactionRowView(transaction: tx)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                        
                        if tx.id != biggest.last?.id {
                            Divider()
                                .padding(.leading, 72)
                                .overlay(Color.borderDefault.opacity(0.3))
                        }
                    }
                }
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
            }
        }
    }
    
    // MARK: - Helper Formatters
    
    private func formatOccurrenceDate(_ str: String) -> String {
        guard let date = DateUtils.parse(str) else { return str }
        let formatter = DateFormatter()
        formatter.dateFormat = "d MMM yyyy"
        return formatter.string(from: date)
    }
    
    private func formatSelectedDateTitle(_ str: String) -> String {
        guard let date = DateUtils.parse(str) else { return str }
        let formatter = DateFormatter()
        formatter.dateFormat = "EEEE, d MMMM yyyy"
        return formatter.string(from: date)
    }
}

#Preview {
    NavigationStack {
        ReportView()
    }
}
