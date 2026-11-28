import SwiftUI

struct TransactionRowView: View {
    let transaction: TransactionResponse
    
    private var isIncome: Bool { transaction.isIncome }
    
    var body: some View {
        HStack(spacing: 14) {
            // Ikon Jenis/Kategori
            ZStack {
                Circle()
                    .fill((isIncome ? Color.statusSuccess : Color.statusDestructive).opacity(0.12))
                    .frame(width: 42, height: 42)
                
                Image(systemName: isIncome ? "arrow.down.left" : "arrow.up.right")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(isIncome ? Color.statusSuccess : Color.statusDestructive)
            }
            
            // Description & Category
            VStack(alignment: .leading, spacing: 4) {
                Text(transaction.description ?? "Untitled")
                    .font(.body)
                    .fontWeight(.medium)
                    .foregroundStyle(Color.primary)
                    .lineLimit(1)
                
                if let categoryName = transaction.category?.name {
                    Text(categoryName)
                        .font(.caption)
                        .foregroundStyle(Color.secondary)
                        .lineLimit(1)
                } else {
                    Text("Uncategorized")
                        .font(.caption2)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.statusWarning)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 1)
                        .background(Color.statusWarning.opacity(0.12))
                        .clipShape(Capsule())
                }
            }
            
            Spacer()
            
            // Nominal
            VStack(alignment: .trailing, spacing: 4) {
                Text((isIncome ? "+" : "-") + CurrencyFormatter.formatIDR(transaction.amountDecimal))
                    .font(.system(.subheadline, design: .rounded))
                    .fontWeight(.semibold)
                    .foregroundStyle(isIncome ? Color.statusSuccess : Color.primary)
            }
        }
        .padding(.vertical, 4)
        .contentShape(Rectangle())
    }
}
