import SwiftUI

struct RecurringTransactionsView: View {
    @State private var viewModel: RecurringTransactionsViewModel
    @State private var isButtonHidden = false
    
    init(initialTab: Int = 0) {
        let vm = RecurringTransactionsViewModel()
        vm.selectedTab = initialTab
        _viewModel = State(initialValue: vm)
    }
    
    var body: some View {
        ZStack(alignment: .bottomTrailing) {
            ScrollView {
                VStack(spacing: 20) {
                // MARK: - Header Summary Card
                VStack(spacing: 12) {
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("Upcoming This Month")
                                .font(.caption)
                                .fontWeight(.medium)
                                .foregroundStyle(.secondary)
                                .textCase(.uppercase)
                            
                            Text("\(viewModel.totalUpcomingCount) \(viewModel.totalUpcomingCount == 1 ? "Bill" : "Bills")")
                                .font(.title2)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                                .contentTransition(.numericText())
                        }
                        
                        Spacer()
                        
                        ZStack {
                            Circle()
                                .fill(Color.foregroundTertiary.opacity(0.12))
                                .frame(width: 48, height: 48)
                            
                            Image(systemName: "repeat.circle.fill")
                                .font(.title2)
                                .foregroundStyle(Color.primary)
                        }
                    }
                    
                    Divider()
                        .overlay(Color.borderDefault.opacity(0.3))
                    
                    HStack {
                        Text("Total Due This Month")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                        
                        Spacer()
                        
                        Text(CurrencyFormatter.formatIDR(viewModel.totalUpcomingAmount))
                            .font(.headline)
                            .fontWeight(.bold)
                            .foregroundStyle(Color.primary)
                            .contentTransition(.numericText())
                    }
                }
                .padding(16)
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
                
                // MARK: - Segment Control (Tab 0: Subscriptions, Tab 1: Calendar)
                Picker("View", selection: $viewModel.selectedTab) {
                    Text("Subscriptions").tag(0)
                    Text("Calendar").tag(1)
                }
                .pickerStyle(.segmented)
                .padding(.horizontal, 16)
                
                // MARK: - Content Section
                if viewModel.isLoading && viewModel.rules.isEmpty && viewModel.occurrences.isEmpty {
                    VStack(spacing: 12) {
                        ProgressView()
                        Text("Loading recurring transactions...")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                    .padding(.vertical, 40)
                } else if viewModel.selectedTab == 0 {
                    // TAB 0: Active Subscriptions with Next Payment Info
                    recurringRulesSection
                } else {
                    // TAB 1: Recurring Calendar
                    recurringCalendarSection
                }
            }
            .padding(.vertical, 16)
            .padding(.bottom, 80) // Clearance for floating action button
            .reportScrollMetrics(coordinateSpace: "RecurringScrollSpace")
        }
        .trackScrollVisibility(isHidden: $isButtonHidden, coordinateSpace: "RecurringScrollSpace")
        
        // MARK: - Floating Add Button (Bottom Right)
        FloatingAddButton(
            action: {
                viewModel.isShowingCreateSheet = true
            },
            accessibilityLabelText: "Create Recurring Subscription",
            isHidden: isButtonHidden
        )
        .padding(.trailing, 20)
        .padding(.bottom, 16)
    }
    .background {
        LiquidGlassBackdrop()
    }
    .navigationTitle("Recurring")
    .navigationBarTitleDisplayMode(.inline)
    .sheet(isPresented: $viewModel.isShowingCreateSheet) {
            RecurringTransactionFormSheet {
                await viewModel.refresh()
            }
        }
        .confirmationDialog(
            "Delete Recurring Subscription?",
            isPresented: $viewModel.isShowingDeleteConfirmation,
            titleVisibility: .visible
        ) {
            Button("Delete", role: .destructive) {
                Task { await viewModel.executeDelete() }
            }
            Button("Cancel", role: .cancel) {
                viewModel.ruleToDelete = nil
            }
        } message: {
            if let rule = viewModel.ruleToDelete {
                Text("Are you sure you want to delete '\(rule.name ?? "this subscription")'?")
            }
        }
        .refreshable {
            await viewModel.refresh()
        }
        .task {
            await viewModel.loadInitialData()
        }
    }
    
    // MARK: - Tab 0: Active Subscriptions with Next Payment Info
    
    @ViewBuilder
    private var recurringRulesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Active Subscriptions")
                    .font(.headline)
                    .fontWeight(.semibold)
                    .foregroundStyle(Color.primary)
                
                Spacer()
                
                if let total = viewModel.totalRulesCount, total > viewModel.rules.count {
                    Text("\(viewModel.rules.count) of \(total) \(total == 1 ? "Service" : "Services")")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                } else {
                    Text("\(viewModel.rules.count) \(viewModel.rules.count == 1 ? "Service" : "Services")")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .padding(.horizontal, 16)
            
            if viewModel.rules.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "plus.circle")
                        .font(.largeTitle)
                        .foregroundStyle(.secondary)
                    Text("No Recurring Subscriptions")
                        .font(.subheadline)
                        .fontWeight(.semibold)
                    Text("Tap the '+' button below to add recurring subscriptions.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(28)
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
            } else {
                VStack(spacing: 12) {
                    ForEach(viewModel.rules) { rule in
                        let nextInfo = viewModel.nextPaymentInfo(for: rule)
                        
                        VStack(alignment: .leading, spacing: 12) {
                            HStack(alignment: .top, spacing: 12) {
                                ZStack {
                                    Circle()
                                        .fill(Color.purple.opacity(0.12))
                                        .frame(width: 44, height: 44)
                                    Image(systemName: rule.category?.icon ?? "repeat")
                                        .font(.system(size: 18, weight: .semibold))
                                        .foregroundStyle(Color.purple)
                                }
                                
                                VStack(alignment: .leading, spacing: 4) {
                                    Text(rule.name ?? "Subscription")
                                        .font(.body)
                                        .fontWeight(.semibold)
                                        .foregroundStyle(Color.primary)
                                    
                                    HStack(spacing: 6) {
                                        Text(periodDisplayText(rule: rule))
                                            .font(.caption2)
                                            .foregroundStyle(.secondary)
                                        
                                        if let cat = rule.category?.name {
                                            Text("•")
                                                .font(.caption2)
                                                .foregroundStyle(.tertiary)
                                            Text(cat)
                                                .font(.caption2)
                                                .foregroundStyle(.secondary)
                                        }
                                    }
                                }
                                
                                Spacer()
                                
                                VStack(alignment: .trailing, spacing: 4) {
                                    if let amount = rule.amount, !amount.isEmpty {
                                        Text(CurrencyFormatter.formatIDR(CurrencyFormatter.parse(amount)))
                                            .font(.subheadline)
                                            .fontWeight(.bold)
                                            .foregroundStyle(Color.primary)
                                    }
                                    
                                    Button(role: .destructive) {
                                        viewModel.confirmDelete(rule: rule)
                                    } label: {
                                        Image(systemName: "trash")
                                            .font(.caption)
                                            .foregroundStyle(Color.statusDestructive.opacity(0.8))
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                            
                            Divider()
                                .overlay(Color.borderDefault.opacity(0.25))
                            
                            // Info Next Payment
                            HStack(spacing: 8) {
                                Image(systemName: "calendar.badge.clock")
                                    .font(.caption)
                                    .foregroundStyle(nextInfo.isUrgent ? Color.orange : Color.accentColor)
                                
                                Text("Due Date:")
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                                
                                Text(nextInfo.formattedDate)
                                    .font(.caption)
                                    .fontWeight(.medium)
                                    .foregroundStyle(Color.primary)
                                
                                Spacer()
                                
                                // Countdown Pill
                                Text(nextInfo.countdownText)
                                    .font(.caption2)
                                    .fontWeight(.semibold)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 3)
                                    .background(
                                        Capsule()
                                            .fill(nextInfo.isUrgent ? Color.orange.opacity(0.15) : Color.accentColor.opacity(0.12))
                                    )
                                    .foregroundStyle(nextInfo.isUrgent ? Color.orange : Color.accentColor)
                            }
                        }
                        .padding(16)
                        .liquidGlass(cornerRadius: 18)
                        .padding(.horizontal, 16)
                        .onAppear {
                            Task {
                                await viewModel.loadNextRulesPageIfNeeded(currentRule: rule)
                            }
                        }
                    }
                    
                    if viewModel.isLoadingNextRulesPage {
                        ProgressView()
                            .padding(.vertical, 16)
                            .frame(maxWidth: .infinity)
                    }
                }
            }
        }
    }
    
    // MARK: - Tab 1: Recurring Calendar
    
    @ViewBuilder
    private var recurringCalendarSection: some View {
        VStack(spacing: 16) {
            // Calendar Box Card
            VStack(spacing: 14) {
                // Month Header & Navigation
                HStack {
                    Button {
                        viewModel.changeMonth(by: -1)
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.subheadline)
                            .fontWeight(.semibold)
                            .foregroundStyle(Color.primary)
                            .frame(width: 32, height: 32)
                            .background(Circle().fill(Color.foregroundTertiary.opacity(0.1)))
                    }
                    
                    Spacer()
                    
                    Text(viewModel.calendarMonthTitle.capitalized)
                        .font(.headline)
                        .fontWeight(.bold)
                        .foregroundStyle(Color.primary)
                    
                    Spacer()
                    
                    Button {
                        viewModel.changeMonth(by: 1)
                    } label: {
                        Image(systemName: "chevron.right")
                            .font(.subheadline)
                            .fontWeight(.semibold)
                            .foregroundStyle(Color.primary)
                            .frame(width: 32, height: 32)
                            .background(Circle().fill(Color.foregroundTertiary.opacity(0.1)))
                    }
                }
                .padding(.horizontal, 4)
                
                // Day of Week Labels (Mon - Sun)
                let weekdays = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
                HStack(spacing: 0) {
                    ForEach(weekdays, id: \.self) { day in
                        Text(day)
                            .font(.caption2)
                            .fontWeight(.semibold)
                            .foregroundStyle(.secondary)
                            .frame(maxWidth: .infinity)
                    }
                }
                
                // Days Grid
                let days = viewModel.calendarDays()
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 7), spacing: 8) {
                    ForEach(Array(days.enumerated()), id: \.offset) { index, day in
                        if let day {
                            calendarCell(for: day)
                        } else {
                            Text("")
                                .frame(height: 40)
                        }
                    }
                }
            }
            .padding(16)
            .liquidGlass(cornerRadius: 20)
            .padding(.horizontal, 16)
            
            // Selected Date Schedule Details
            selectedDateScheduleSection
        }
    }
    
    @ViewBuilder
    private func calendarCell(for day: Date) -> some View {
        let calendar = Calendar.current
        let isSelected = calendar.isDate(day, inSameDayAs: viewModel.selectedCalendarDate)
        let isToday = calendar.isDateInToday(day)
        let hasPayments = viewModel.hasOccurrences(on: day)
        let dayNum = calendar.component(.day, from: day)
        
        Button {
            viewModel.selectedCalendarDate = day
        } label: {
            VStack(spacing: 3) {
                Text("\(dayNum)")
                    .font(.subheadline)
                    .fontWeight(isSelected || isToday ? .bold : .regular)
                    .foregroundStyle(isSelected ? Color.white : (isToday ? Color.accentColor : Color.primary))
                
                // Indicator Dot
                if hasPayments {
                    Circle()
                        .fill(isSelected ? Color.white : Color.purple)
                        .frame(width: 5, height: 5)
                } else {
                    Circle()
                        .fill(Color.clear)
                        .frame(width: 5, height: 5)
                }
            }
            .frame(maxWidth: .infinity)
            .frame(height: 40)
            .background(
                ZStack {
                    if isSelected {
                        Circle()
                            .fill(Color.accentColor)
                    } else if isToday {
                        Circle()
                            .strokeBorder(Color.accentColor, lineWidth: 1.5)
                    }
                }
            )
        }
        .buttonStyle(.plain)
    }
    
    // MARK: - Selected Date Detail Section
    
    @ViewBuilder
    private var selectedDateScheduleSection: some View {
        let selectedOccurrences = viewModel.occurrencesForSelectedDate
        let dateTitle = DateUtils.formatDisplay(DateUtils.toISO(viewModel.selectedCalendarDate))
        
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text("Schedule: \(dateTitle)")
                    .font(.headline)
                    .fontWeight(.semibold)
                    .foregroundStyle(Color.primary)
                
                Spacer()
                
                if !selectedOccurrences.isEmpty {
                    Text("\(selectedOccurrences.count) \(selectedOccurrences.count == 1 ? "Bill" : "Bills")")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .padding(.horizontal, 16)
            
            if selectedOccurrences.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "calendar.badge.checkmark")
                        .font(.title2)
                        .foregroundStyle(Color.statusSuccess)
                    Text("No Bills Due")
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundStyle(Color.primary)
                    Text("No recurring transactions scheduled on this date.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(20)
                .liquidGlass(cornerRadius: 18)
                .padding(.horizontal, 16)
            } else {
                VStack(spacing: 1) {
                    ForEach(selectedOccurrences, id: \.idString) { occ in
                        HStack(spacing: 12) {
                            ZStack {
                                Circle()
                                    .fill(occ.status == "EXISTING" ? Color.statusSuccess.opacity(0.12) : Color.purple.opacity(0.12))
                                    .frame(width: 40, height: 40)
                                Image(systemName: occ.status == "EXISTING" ? "checkmark" : "repeat")
                                    .font(.system(size: 16, weight: .semibold))
                                    .foregroundStyle(occ.status == "EXISTING" ? Color.statusSuccess : Color.purple)
                            }
                            
                            VStack(alignment: .leading, spacing: 2) {
                                Text(occ.description ?? "Recurring Bill")
                                    .font(.subheadline)
                                    .fontWeight(.semibold)
                                    .foregroundStyle(Color.primary)
                                
                                HStack(spacing: 4) {
                                    if let cat = occ.category?.name {
                                        Text(cat)
                                    }
                                    if let st = occ.status {
                                        Text("•")
                                        Text(st == "EXISTING" ? "Paid" : "Upcoming")
                                            .foregroundStyle(st == "EXISTING" ? Color.statusSuccess : Color.orange)
                                    }
                                }
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                            }
                            
                            Spacer()
                            
                            Text(CurrencyFormatter.formatIDR(CurrencyFormatter.parse(occ.amount)))
                                .font(.subheadline)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 12)
                        
                        if occ.idString != selectedOccurrences.last?.idString {
                            Divider()
                                .padding(.leading, 68)
                                .overlay(Color.borderDefault.opacity(0.3))
                        }
                    }
                }
                .liquidGlass(cornerRadius: 18)
                .padding(.horizontal, 16)
            }
        }
    }
    
    private func periodDisplayText(rule: RecurringTransactionResponse) -> String {
        let freq = rule.frequency ?? 1
        let p = (rule.period ?? "MONTHLY").uppercased()
        switch p {
        case "DAILY": return freq == 1 ? "Daily" : "Every \(freq) Days"
        case "WEEKLY": return freq == 1 ? "Weekly" : "Every \(freq) Weeks"
        case "YEARLY": return freq == 1 ? "Yearly" : "Every \(freq) Years"
        case "MONTHLY": fallthrough
        default: return freq == 1 ? "Monthly" : "Every \(freq) Months"
        }
    }
}

#Preview {
    NavigationStack {
        RecurringTransactionsView()
    }
}
