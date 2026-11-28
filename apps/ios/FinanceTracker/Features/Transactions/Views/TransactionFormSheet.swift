import SwiftUI

struct TransactionFormSheet: View {
    @Environment(\.dismiss) private var dismiss
    @State private var viewModel: TransactionFormViewModel
    
    let onSaveSuccess: () -> Void
    
    init(
        transactionService: any TransactionServiceProtocol = DependencyContainer.shared.transactionService,
        categories: [TransactionCategoryResponse],
        transaction: TransactionResponse? = nil,
        onSaveSuccess: @escaping () -> Void
    ) {
        _viewModel = State(initialValue: TransactionFormViewModel(
            transactionService: transactionService,
            categories: categories,
            transaction: transaction
        ))
        self.onSaveSuccess = onSaveSuccess
    }
    
    @State private var isShowingDeleteDialog = false
    
    var body: some View {
        NavigationStack {
            Form {
                // MARK: - Transaction Type (Expense / Income)
                Section {
                    Picker("Type", selection: $viewModel.type) {
                        Text("Expense").tag("EXPENSE")
                        Text("Income").tag("INCOME")
                    }
                    .pickerStyle(.segmented)
                    .listRowBackground(Color.clear)
                    .listRowInsets(EdgeInsets(top: 8, leading: 0, bottom: 8, trailing: 0))
                }
                
                // MARK: - Amount
                Section("Amount") {
                    HStack(spacing: 8) {
                        Text("Rp")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundStyle(.secondary)
                        
                        TextField("0", text: $viewModel.amountString)
                            .font(.system(size: 28, weight: .bold, design: .rounded))
                            .keyboardType(.numberPad)
                    }
                    .padding(.vertical, 4)
                    
                    if viewModel.amountDecimal > 0 {
                        Text(CurrencyFormatter.formatIDR(viewModel.amountDecimal))
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                
                // MARK: - Transaction Details
                Section("Details") {
                    TextField("Description", text: $viewModel.description)
                        .textInputAutocapitalization(.sentences)
                    
                    // Category Picker
                    Picker("Category", selection: $viewModel.selectedCategoryId) {
                        Text("Uncategorized").tag(nil as Int?)
                        
                        ForEach(viewModel.categories) { cat in
                            Text(cat.name ?? "Category").tag(cat.id as Int?)
                        }
                    }
                    
                    // Date
                    DatePicker("Date", selection: $viewModel.date, displayedComponents: .date)
                }
                
                // MARK: - Error Message
                if let error = viewModel.errorMessage {
                    Section {
                        Text(error)
                            .font(.footnote)
                            .foregroundStyle(Color.statusDestructive)
                    }
                }
                
                // MARK: - Delete Action
                if viewModel.isEditing {
                    Section {
                        Button(role: .destructive) {
                            isShowingDeleteDialog = true
                        } label: {
                            HStack {
                                Spacer()
                                if viewModel.isDeleting {
                                    ProgressView()
                                } else {
                                    Text("Delete Transaction")
                                        .fontWeight(.medium)
                                }
                                Spacer()
                            }
                        }
                        .disabled(viewModel.isLoading || viewModel.isDeleting)
                    }
                }
            }
            .navigationTitle(viewModel.isEditing ? "Edit Transaction" : "New Transaction")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        Task {
                            await viewModel.save()
                            if viewModel.isSuccess {
                                UINotificationFeedbackGenerator().notificationOccurred(.success)
                                onSaveSuccess()
                                dismiss()
                            }
                        }
                    }
                    .fontWeight(.semibold)
                    .disabled(viewModel.isLoading || viewModel.description.isEmpty || viewModel.amountString.isEmpty)
                }
            }
            .confirmationDialog("Delete Transaction?", isPresented: $isShowingDeleteDialog, titleVisibility: .visible) {
                Button("Delete", role: .destructive) {
                    Task {
                        await viewModel.delete()
                        if viewModel.isSuccess {
                            UINotificationFeedbackGenerator().notificationOccurred(.success)
                            onSaveSuccess()
                            dismiss()
                        }
                    }
                }
                Button("Cancel", role: .cancel) {}
            } message: {
                Text("This action cannot be undone.")
            }
        }
    }
}
