import SwiftUI

struct UncategorizedTransactionsSheet: View {
    @Environment(\.dismiss) private var dismiss
    let uncategorizedTransactions: [TransactionResponse]
    let categories: [TransactionCategoryResponse]
    let onSelectTransaction: (TransactionResponse) -> Void
    let onRefresh: () async -> Void
    
    var body: some View {
        NavigationStack {
            Group {
                if uncategorizedTransactions.isEmpty {
                    ContentUnavailableView {
                        Label("All Caught Up", systemImage: "checkmark.circle.fill")
                            .foregroundStyle(Color.statusSuccess)
                    } description: {
                        Text("All your transactions have categories assigned.")
                    }
                } else {
                    List {
                        Section {
                            HStack(spacing: 12) {
                                Image(systemName: "exclamationmark.triangle.fill")
                                    .font(.title2)
                                    .foregroundStyle(Color.statusWarning)
                                
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("\(uncategorizedTransactions.count) Uncategorized")
                                        .font(.subheadline)
                                        .fontWeight(.semibold)
                                    
                                    Text("Assign categories to keep your budget and reports accurate.")
                                        .font(.caption)
                                        .foregroundStyle(.secondary)
                                }
                            }
                            .padding(.vertical, 4)
                        }
                        
                        Section("Transactions") {
                            ForEach(uncategorizedTransactions) { transaction in
                                Button {
                                    onSelectTransaction(transaction)
                                } label: {
                                    HStack(spacing: 12) {
                                        ZStack {
                                            Circle()
                                                .fill(Color.statusWarning.opacity(0.14))
                                                .frame(width: 38, height: 38)
                                            
                                            Image(systemName: "tag.slash.fill")
                                                .font(.system(size: 14, weight: .bold))
                                                .foregroundStyle(Color.statusWarning)
                                        }
                                        
                                        VStack(alignment: .leading, spacing: 3) {
                                            Text(transaction.description ?? "Untitled")
                                                .font(.body)
                                                .fontWeight(.medium)
                                                .foregroundStyle(Color.primary)
                                            
                                            Text(DateUtils.formatDisplay(transaction.date))
                                                .font(.caption)
                                                .foregroundStyle(.secondary)
                                        }
                                        
                                        Spacer()
                                        
                                        VStack(alignment: .trailing, spacing: 3) {
                                            Text((transaction.isIncome ? "+" : "-") + CurrencyFormatter.formatIDR(transaction.amountDecimal))
                                                .font(.system(.subheadline, design: .rounded))
                                                .fontWeight(.semibold)
                                                .foregroundStyle(transaction.isIncome ? Color.statusSuccess : Color.primary)
                                            
                                            HStack(spacing: 2) {
                                                Text("Categorize")
                                                    .font(.caption2)
                                                    .fontWeight(.medium)
                                                Image(systemName: "chevron.right")
                                                    .font(.caption2)
                                            }
                                            .foregroundStyle(Color.accentColor)
                                        }
                                    }
                                    .padding(.vertical, 4)
                                    .contentShape(Rectangle())
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    .listStyle(.insetGrouped)
                }
            }
            .navigationTitle("Notifications")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Done") {
                        dismiss()
                    }
                }
            }
        }
    }
}

#Preview {
    UncategorizedTransactionsSheet(
        uncategorizedTransactions: [
            TransactionResponse(
                id: 1,
                description: "Kopi Kenangan",
                amount: "28000",
                type: "EXPENSE",
                date: "2026-11-14",
                category: nil
            )
        ],
        categories: [],
        onSelectTransaction: { _ in },
        onRefresh: {}
    )
}
