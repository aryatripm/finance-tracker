import SwiftUI

struct NetCashFlowCarouselView: View {
    @Binding var selectedIndex: Int
    let todayNet: Decimal
    let todayIncome: Decimal
    let todayExpense: Decimal
    let yesterdayComparisonString: String
    let yesterdayPercentage: Double
    
    let monthNet: Decimal
    let monthIncome: Decimal
    let monthExpense: Decimal
    let monthComparisonString: String
    let monthPercentage: Double
    var onReportTap: (() -> Void)? = nil
    
    var body: some View {
        VStack(spacing: 12) {
            TabView(selection: $selectedIndex) {
                // MARK: - Card 1: Net Cash Flow Today
                cashFlowCard(
                    title: "Today",
                    netAmount: todayNet,
                    income: todayIncome,
                    expense: todayExpense,
                    comparisonText: yesterdayComparisonString,
                    growthPercentage: yesterdayPercentage
                )
                .tag(0)
                
                // MARK: - Card 2: Net Cash Flow This Month
                cashFlowCard(
                    title: "This Month",
                    netAmount: monthNet,
                    income: monthIncome,
                    expense: monthExpense,
                    comparisonText: monthComparisonString,
                    growthPercentage: monthPercentage,
                    trailingAction: {
                        if let onReportTap {
                            Button(action: onReportTap) {
                                reportButtonLabel
                            }
                            .buttonStyle(.plain)
                        } else {
                            NavigationLink(value: HomeNavigationRoute.report) {
                                reportButtonLabel
                            }
                            .buttonStyle(.plain)
                        }
                    }
                )
                .tag(1)
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .frame(height: 195)
            
            // Custom Page Indicator Dots
            HStack(spacing: 6) {
                ForEach(0..<2) { index in
                    Capsule()
                        .fill(selectedIndex == index ? Color.primary : Color.foregroundTertiary.opacity(0.3))
                        .frame(width: selectedIndex == index ? 20 : 6, height: 6)
                        .animation(.easeInOut(duration: 0.25), value: selectedIndex)
                }
            }
        }
    }
    
    // MARK: - Card Component
    
    @ViewBuilder
    private func cashFlowCard<TrailingContent: View>(
        title: String,
        netAmount: Decimal,
        income: Decimal,
        expense: Decimal,
        comparisonText: String,
        growthPercentage: Double,
        @ViewBuilder trailingAction: () -> TrailingContent = { EmptyView() }
    ) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            // Header Title
            HStack {
                Text(title)
                    .font(.subheadline)
                    .fontWeight(.medium)
                    .foregroundStyle(.secondary)
                
                Spacer()
                
                Image(systemName: "calendar")
                    .font(.caption2)
                    .foregroundStyle(.tertiary)
            }
            
            // Big Amount
            Text(CurrencyFormatter.formatSignedIDR(netAmount))
                .font(.system(size: 30, weight: .bold, design: .rounded))
                .foregroundStyle(netAmount >= 0 ? Color.primary : Color.statusDestructive)
                .lineLimit(1)
                .minimumScaleFactor(0.75)
            
            // Breakdown row
            HStack(spacing: 16) {
                HStack(spacing: 4) {
                    Image(systemName: "arrow.down.left")
                        .font(.caption2)
                    Text(CurrencyFormatter.formatIDR(income))
                        .font(.caption)
                        .fontWeight(.medium)
                }
                .foregroundStyle(Color.statusSuccess)
                
                HStack(spacing: 4) {
                    Image(systemName: "arrow.up.right")
                        .font(.caption2)
                    Text(CurrencyFormatter.formatIDR(expense))
                        .font(.caption)
                        .fontWeight(.medium)
                }
                .foregroundStyle(Color.statusDestructive)
            }
            
            Divider()
                .overlay(Color.borderDefault.opacity(0.3))
            
            // Comparison Badge / Pill & Action
            HStack {
                comparisonBadge(text: comparisonText, percentage: growthPercentage)
                Spacer()
                trailingAction()
            }
        }
        .padding(18)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 4)
    }
    
    // MARK: - Report Button
    
    private var reportButtonLabel: some View {
        HStack(spacing: 4) {
            Text("Report")
                .font(.caption)
                .fontWeight(.semibold)
            Image(systemName: "chevron.right")
                .font(.caption2)
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 5)
        .foregroundStyle(Color.primary)
        .liquidGlassPill()
    }
    
    // MARK: - Comparison Badge
    
    @ViewBuilder
    private func comparisonBadge(text: String, percentage: Double) -> some View {
        HStack(spacing: 6) {
            Image(systemName: percentage >= 0 ? "arrow.trend.up" : "arrow.trend.down")
                .font(.caption2)
            
            Text(text)
                .font(.caption)
                .fontWeight(.semibold)
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 5)
        .foregroundStyle(percentage >= 0 ? Color.primary : Color.statusDestructive)
        .liquidGlassPill()
    }
}

#Preview {
    NavigationStack {
        NetCashFlowCarouselView(
            selectedIndex: .constant(1),
            todayNet: 1150000,
            todayIncome: 1500000,
            todayExpense: 350000,
            yesterdayComparisonString: "0% from yesterday",
            yesterdayPercentage: 0.0,
            monthNet: 14650000,
            monthIncome: 25000000,
            monthExpense: 10350000,
            monthComparisonString: "+12% from last month",
            monthPercentage: 12.0
        )
        .padding()
    }
}
