import SwiftUI

struct AssetSummaryCard: View {
    let summary: AssetSummaryResponse?
    
    private var totalValue: Decimal {
        summary?.totalValue ?? 0
    }
    
    private var totalCost: Decimal {
        summary?.totalCost ?? 0
    }
    
    private var totalProfitLoss: Decimal {
        summary?.totalProfitLoss ?? 0
    }
    
    private var profitLossPercentage: Decimal {
        summary?.totalProfitLossPercentage ?? 0
    }
    
    private var isProfitable: Bool {
        totalProfitLoss >= 0
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            // Header
            HStack {
                Text("Total Portfolio")
                    .font(.caption)
                    .fontWeight(.medium)
                    .foregroundStyle(.secondary)
                    .textCase(.uppercase)
                
                Spacer()
                
                if let breakdown = summary?.breakdown, !breakdown.isEmpty {
                    let totalItems = breakdown.compactMap(\.count).reduce(0, +)
                    Text("\(totalItems) Assets")
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 2)
                        .background(Color(.tertiarySystemFill))
                        .clipShape(Capsule())
                }
            }
            
            // Total Nilai Aset Saat Ini
            VStack(alignment: .leading, spacing: 4) {
                Text(CurrencyFormatter.formatIDR(totalValue))
                    .font(.system(size: 28, weight: .bold, design: .rounded))
                    .foregroundStyle(Color.primary)
                
                // Profit / Loss Badge
                HStack(spacing: 6) {
                    Image(systemName: isProfitable ? "arrow.up.right" : "arrow.down.right")
                        .font(.caption2)
                    
                    Text("\(CurrencyFormatter.formatSignedIDR(totalProfitLoss)) (\(String(format: "%.2f", NSDecimalNumber(decimal: profitLossPercentage).doubleValue))%)")
                        .font(.caption)
                        .fontWeight(.semibold)
                }
                .foregroundStyle(isProfitable ? Color.statusSuccess : Color.statusDestructive)
            }
            
            Divider()
                .overlay(Color.borderDefault.opacity(0.4))
            
            // Cost vs Current Value
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Total Cost Basis")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                    Text(CurrencyFormatter.formatIDR(totalCost))
                        .font(.subheadline)
                        .fontWeight(.medium)
                }
                
                Spacer()
                
                VStack(alignment: .trailing, spacing: 2) {
                    Text("Net Value")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                    Text(CurrencyFormatter.formatIDR(totalValue))
                        .font(.subheadline)
                        .fontWeight(.medium)
                }
            }
            
            // Breakdown Chips per Jenis Aset (jika ada)
            if let breakdown = summary?.breakdown, !breakdown.isEmpty {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(breakdown) { item in
                            if let type = item.type {
                                HStack(spacing: 5) {
                                    Image(systemName: type.iconName)
                                        .font(.caption2)
                                    Text(type.displayName)
                                        .font(.caption2)
                                        .fontWeight(.medium)
                                    if let count = item.count {
                                        Text("(\(count))")
                                            .font(.caption2)
                                            .foregroundStyle(.secondary)
                                    }
                                }
                                .padding(.horizontal, 10)
                                .padding(.vertical, 5)
                                .background(Color(.tertiarySystemFill))
                                .clipShape(Capsule())
                            }
                        }
                    }
                }
                .padding(.top, 2)
            }
        }
        .padding(16)
        .background(Color.surfaceCard)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(Color.borderDefault.opacity(0.3), lineWidth: 1)
        )
    }
}
