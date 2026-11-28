import SwiftUI

struct BudgetCardView: View {
    let category: TransactionCategoryResponse
    
    private var budgetDecimal: Decimal { category.budgetDecimal }
    private var usedDecimal: Decimal { category.usedBudgetDecimal }
    private var remainingDecimal: Decimal { category.remainingBudgetDecimal }
    
    private var usageRatio: Double {
        category.budgetUsageRatio
    }
    
    private var usagePercentage: Double {
        category.budgetUsagePercentage
    }
    
    private var statusColor: Color {
        if usagePercentage >= 100 {
            return Color.statusDestructive
        } else if usagePercentage >= 75 {
            return Color.statusWarning
        } else {
            return Color.statusSuccess
        }
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            // Header: Category Name & Percentage Badge
            HStack {
                HStack(spacing: 8) {
                    ZStack {
                        Circle()
                            .fill(statusColor.opacity(0.14))
                            .frame(width: 32, height: 32)
                        
                        Image(systemName: iconName(for: category.name))
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(statusColor)
                    }
                    
                    Text(category.name ?? "Category")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                        .lineLimit(1)
                }
                
                Spacer()
                
                Text(String(format: "%.0f%%", usagePercentage))
                    .font(.caption)
                    .fontWeight(.bold)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 3)
                    .foregroundStyle(statusColor)
                    .background(statusColor.opacity(0.12))
                    .liquidGlassPill(hasBorder: true, hasShadow: false)
            }
            
            // Available / Remaining Budget
            VStack(alignment: .leading, spacing: 2) {
                Text("Remaining")
                    .font(.caption2)
                    .foregroundStyle(.secondary)
                    .textCase(.uppercase)
                
                Text(CurrencyFormatter.formatIDR(remainingDecimal))
                    .font(.system(size: 18, weight: .bold, design: .rounded))
                    .foregroundStyle(remainingDecimal > 0 ? Color.primary : Color.statusDestructive)
                    .lineLimit(1)
            }
            
            // Progress Bar
            GeometryReader { geometry in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.foregroundTertiary.opacity(0.15))
                        .frame(height: 8)
                    
                    Capsule()
                        .fill(statusColor)
                        .frame(width: max(0, min(geometry.size.width * CGFloat(usageRatio), geometry.size.width)), height: 8)
                        .animation(.easeInOut(duration: 0.3), value: usageRatio)
                }
            }
            .frame(height: 8)
            
            // Footer: Used vs Total Budget
            HStack {
                Text("Spent \(CurrencyFormatter.formatIDR(usedDecimal))")
                    .font(.caption2)
                    .foregroundStyle(.secondary)
                
                Spacer()
                
                Text("of \(CurrencyFormatter.formatIDR(budgetDecimal))")
                    .font(.caption2)
                    .foregroundStyle(.secondary)
            }
        }
        .padding(14)
        .frame(width: 250)
        .liquidGlass(cornerRadius: 18)
    }
    
    private func iconName(for name: String?) -> String {
        guard let name = name?.lowercased() else { return "tag.fill" }
        if name.contains("makan") || name.contains("food") { return "fork.knife" }
        if name.contains("trans") || name.contains("bensin") { return "car.fill" }
        if name.contains("belanja") || name.contains("shop") { return "cart.fill" }
        if name.contains("gaji") || name.contains("salary") { return "banknote.fill" }
        if name.contains("hiburan") || name.contains("game") { return "gamecontroller.fill" }
        if name.contains("tagihan") || name.contains("listrik") { return "bolt.fill" }
        return "tag.fill"
    }
}

#Preview {
    BudgetCardView(
        category: TransactionCategoryResponse(
            id: 1,
            name: "Makanan",
            budget: "3000000",
            usedBudget: "1850000",
            remainingBudget: "1150000"
        )
    )
    .padding()
}
