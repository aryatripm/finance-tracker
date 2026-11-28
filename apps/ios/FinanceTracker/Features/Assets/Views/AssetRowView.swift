import SwiftUI

struct AssetRowView: View {
    let asset: AssetResponse
    
    private var isProfitable: Bool {
        asset.isProfitable
    }
    
    private var profitLossValue: Decimal {
        asset.profitLoss ?? 0
    }
    
    private var profitLossPercentage: Decimal {
        asset.profitLossPercentage ?? 0
    }
    
    var body: some View {
        HStack(spacing: 14) {
            // Ikon Tipe Aset
            ZStack {
                Circle()
                    .fill(Color(.tertiarySystemFill))
                    .frame(width: 44, height: 44)
                
                Image(systemName: asset.type?.iconName ?? "circle.grid.2x2.fill")
                    .font(.system(size: 18))
                    .foregroundStyle(Color.primary)
            }
            
            // Nama Aset, Ticker, dan Quantity
            VStack(alignment: .leading, spacing: 4) {
                HStack(spacing: 6) {
                    Text(asset.name ?? "Unnamed Asset")
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundStyle(Color.primary)
                        .lineLimit(1)
                    
                    if let symbol = asset.symbol, !symbol.isEmpty {
                        Text(symbol)
                            .font(.caption2)
                            .fontWeight(.bold)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color(.secondarySystemFill))
                            .clipShape(RoundedRectangle(cornerRadius: 4, style: .continuous))
                    }
                }
                
                HStack(spacing: 4) {
                    if let qty = asset.quantity {
                        Text("\(qty.description) unit")
                    }
                    if let typeName = asset.type?.displayName {
                        Text("• \(typeName)")
                    }
                }
                .font(.caption)
                .foregroundStyle(Color.secondary)
                .lineLimit(1)
            }
            
            Spacer()
            
            // Total Nilai dan P/L
            VStack(alignment: .trailing, spacing: 4) {
                Text(CurrencyFormatter.formatIDR(asset.totalValue ?? 0))
                    .font(.system(.subheadline, design: .rounded))
                    .fontWeight(.semibold)
                    .foregroundStyle(Color.primary)
                
                HStack(spacing: 2) {
                    Image(systemName: isProfitable ? "arrow.up.right" : "arrow.down.right")
                        .font(.system(size: 9, weight: .bold))
                    
                    Text("\(CurrencyFormatter.formatSignedIDR(profitLossValue)) (\(String(format: "%.1f", NSDecimalNumber(decimal: profitLossPercentage).doubleValue))%)")
                        .font(.caption2)
                        .fontWeight(.semibold)
                }
                .foregroundStyle(isProfitable ? Color.statusSuccess : Color.statusDestructive)
            }
        }
        .padding(.vertical, 4)
        .contentShape(Rectangle())
    }
}
