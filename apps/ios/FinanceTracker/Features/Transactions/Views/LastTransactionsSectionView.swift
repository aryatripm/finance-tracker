import SwiftUI

struct LastTransactionsSectionView: View {
    let dateGroups: [TransactionDateGroup]
    let onSelectTransaction: (TransactionResponse) -> Void
    var onSeeMore: (() -> Void)? = nil
    
    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            // Section Title
            HStack {
                Text("Recent Transactions")
                    .font(.title3)
                    .fontWeight(.bold)
                    .foregroundStyle(Color.primary)
                
                Spacer()
                
                if let onSeeMore {
                    Button(action: onSeeMore) {
                        seeMoreButton
                    }
                    .buttonStyle(.plain)
                } else {
                    NavigationLink(value: HomeNavigationRoute.transactions) {
                        seeMoreButton
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 4)
            
            if dateGroups.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "tray")
                        .font(.largeTitle)
                        .foregroundStyle(.tertiary)
                    Text("No recent transactions")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 32)
                .liquidGlass(cornerRadius: 18)
            } else {
                VStack(spacing: 16) {
                    ForEach(dateGroups) { group in
                        VStack(alignment: .leading, spacing: 8) {
                            // Section Header Per Day
                            HStack {
                                Text(group.formattedDate)
                                    .font(.caption)
                                    .fontWeight(.semibold)
                                    .foregroundStyle(.secondary)
                                    .textCase(.uppercase)
                                
                                Spacer()
                                
                                Text("\(group.transactions.count) \(group.transactions.count == 1 ? "transaction" : "transactions")")
                                    .font(.caption2)
                                    .foregroundStyle(.tertiary)
                            }
                            .padding(.horizontal, 6)
                            
                            // Transactions List (Liquid Glass Container)
                            VStack(spacing: 1) {
                                ForEach(group.transactions) { transaction in
                                    Button {
                                        onSelectTransaction(transaction)
                                    } label: {
                                        TransactionRowView(transaction: transaction)
                                            .padding(.horizontal, 14)
                                            .padding(.vertical, 8)
                                    }
                                    .buttonStyle(.plain)
                                    
                                    if transaction.id != group.transactions.last?.id {
                                        Divider()
                                            .padding(.leading, 68)
                                            .overlay(Color.borderDefault.opacity(0.3))
                                    }
                                }
                            }
                            .liquidGlass(cornerRadius: 18)
                        }
                    }
                }
            }
        }
    }
    
    // MARK: - See More Button
    
    private var seeMoreButton: some View {
        HStack(spacing: 4) {
            Text("See More")
                .font(.subheadline)
                .fontWeight(.medium)
            Image(systemName: "chevron.right")
                .font(.caption2)
        }
        .foregroundStyle(Color.secondary)
    }
}

#Preview {
    NavigationStack {
        LastTransactionsSectionView(
            dateGroups: [
                TransactionDateGroup(
                    date: "2026-11-14",
                    formattedDate: "Today, Nov 14, 2026",
                    transactions: [
                        TransactionResponse(id: 1, description: "Salary", amount: "15000000", type: "INCOME", date: "2026-11-14", category: TransactionCategoryResponse(id: 1, name: "Salary")),
                        TransactionResponse(id: 2, description: "Lunch", amount: "50000", type: "EXPENSE", date: "2026-11-14", category: TransactionCategoryResponse(id: 2, name: "Food")),
                        TransactionResponse(id: 3, description: "Coffee", amount: "28000", type: "EXPENSE", date: "2026-11-14", category: nil)
                    ]
                )
            ],
            onSelectTransaction: { _ in }
        )
        .padding()
    }
}
