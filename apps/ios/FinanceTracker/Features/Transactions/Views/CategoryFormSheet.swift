import SwiftUI

struct CategoryFormSheet: View {
    @Environment(\.dismiss) private var dismiss
    
    let categoryToEdit: TransactionCategoryResponse?
    let availableParents: [TransactionCategoryResponse]
    let onSaved: () async -> Void
    
    @State private var name: String = ""
    @State private var budgetString: String = ""
    @State private var icon: String = "tag.fill"
    @State private var selectedParentId: Int?
    @State private var isLoading = false
    @State private var errorMessage: String?
    
    private let transactionService: any TransactionCategoryServiceProtocol
    
    private let availableIcons = [
        "tag.fill", "cart.fill", "fork.knife", "car.fill", "house.fill",
        "film.fill", "gamecontroller.fill", "heart.fill", "cross.case.fill",
        "airplane", "book.fill", "graduationcap.fill", "gift.fill", "banknote.fill",
        "repeat", "wifi", "fuelpump.fill", "basket.fill", "tv.fill"
    ]
    
    init(
        category: TransactionCategoryResponse? = nil,
        availableParents: [TransactionCategoryResponse] = [],
        transactionService: any TransactionCategoryServiceProtocol = DependencyContainer.shared.transactionService,
        onSaved: @escaping () async -> Void
    ) {
        self.categoryToEdit = category
        self.availableParents = availableParents
        self.transactionService = transactionService
        self.onSaved = onSaved
        _name = State(initialValue: category?.name ?? "")
        _budgetString = State(initialValue: category?.budget ?? "")
        _icon = State(initialValue: category?.icon ?? "tag.fill")
        _selectedParentId = State(initialValue: category?.parent?.id)
    }
    
    var body: some View {
        NavigationStack {
            Form {
                if let errorMessage {
                    Section {
                        Text(errorMessage)
                            .font(.caption)
                            .foregroundStyle(Color.statusDestructive)
                    }
                }
                
                Section("Category Details") {
                    TextField("Category Name", text: $name)
                    
                    TextField("Monthly Budget (Optional)", text: $budgetString)
                        .keyboardType(.decimalPad)
                    
                    Picker("Parent Category (Optional)", selection: $selectedParentId) {
                        Text("None (Main Category)").tag(nil as Int?)
                        ForEach(availableParents) { parent in
                            Text(parent.name ?? "Category \(parent.id)").tag(parent.id as Int?)
                        }
                    }
                }
                
                Section("Select Icon") {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 6), spacing: 12) {
                        ForEach(availableIcons, id: \.self) { item in
                            Button {
                                icon = item
                            } label: {
                                Image(systemName: item)
                                    .font(.title3)
                                    .frame(width: 40, height: 40)
                                    .foregroundStyle(icon == item ? Color.white : Color.primary)
                                    .background(
                                        Circle()
                                            .fill(icon == item ? Color.accentColor : Color.foregroundTertiary.opacity(0.12))
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.vertical, 6)
                }
            }
            .navigationTitle(categoryToEdit == nil ? "New Category" : "Edit Category")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        Task { await save() }
                    }
                    .disabled(name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || isLoading)
                }
            }
        }
    }
    
    private func save() async {
        let trimmedName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedName.isEmpty else {
            errorMessage = "Category name is required."
            return
        }
        
        let cleanedBudget = budgetString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        let decimalBudget: Decimal? = cleanedBudget.isEmpty ? nil : Decimal(string: cleanedBudget)
        
        isLoading = true
        errorMessage = nil
        
        do {
            if let existing = categoryToEdit {
                let request = UpdateTransactionCategoryRequest(
                    name: trimmedName,
                    icon: icon,
                    parentId: selectedParentId,
                    budget: decimalBudget
                )
                _ = try await transactionService.updateCategory(id: existing.id, request: request)
            } else {
                let request = CreateTransactionCategoryRequest(
                    name: trimmedName,
                    icon: icon,
                    parentId: selectedParentId,
                    budget: decimalBudget
                )
                _ = try await transactionService.createCategory(request: request)
            }
            await onSaved()
            dismiss()
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
}
