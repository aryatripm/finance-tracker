import Foundation
import SwiftUI

@Observable
final class TransactionFormViewModel {
    var description = ""
    var amountString = ""
    var type = "EXPENSE" // "EXPENSE" atau "INCOME"
    var date = Date()
    var selectedCategoryId: Int?
    
    var categories: [TransactionCategoryResponse] = []
    var isLoading = false
    var isDeleting = false
    var errorMessage: String?
    var isSuccess = false
    
    let transactionToEdit: TransactionResponse?
    private let transactionService: any TransactionServiceProtocol
    
    var isEditing: Bool { transactionToEdit != nil }
    
    init(
        transactionService: any TransactionServiceProtocol = DependencyContainer.shared.transactionService,
        categories: [TransactionCategoryResponse],
        transaction: TransactionResponse? = nil
    ) {
        self.transactionService = transactionService
        self.categories = categories
        self.transactionToEdit = transaction
        
        if let transaction {
            self.description = transaction.description ?? ""
            self.amountString = transaction.amount ?? ""
            self.type = transaction.type?.uppercased() ?? "EXPENSE"
            self.date = DateUtils.parse(transaction.date) ?? Date()
            self.selectedCategoryId = transaction.category?.id
        }
    }
    
    // Preview kalkulasi amount ke Decimal
    var amountDecimal: Decimal {
        CurrencyFormatter.parse(amountString)
    }
    
    var isIncome: Bool {
        get { type == "INCOME" }
        set { type = newValue ? "INCOME" : "EXPENSE" }
    }
    
    func save() async {
        let trimmedDesc = description.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedDesc.isEmpty else {
            errorMessage = "Description is required."
            return
        }
        
        let cleanedAmount = amountString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        guard let decimalVal = Decimal(string: cleanedAmount), decimalVal > 0 else {
            errorMessage = "Amount must be greater than 0."
            return
        }
        
        isLoading = true
        errorMessage = nil
        
        let dateString = DateUtils.toISO(date)
        
        do {
            if let existing = transactionToEdit {
                let request = UpdateTransactionRequest(
                    description: trimmedDesc,
                    amount: cleanedAmount,
                    type: type,
                    date: dateString,
                    categoryId: selectedCategoryId
                )
                _ = try await transactionService.updateTransaction(id: existing.id, request: request)
            } else {
                let request = CreateTransactionRequest(
                    description: trimmedDesc,
                    amount: cleanedAmount,
                    type: type,
                    date: dateString,
                    categoryId: selectedCategoryId
                )
                _ = try await transactionService.createTransaction(request: request)
            }
            isSuccess = true
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    func delete() async {
        guard let existing = transactionToEdit else { return }
        isDeleting = true
        errorMessage = nil
        
        do {
            try await transactionService.deleteTransaction(id: existing.id)
            isSuccess = true
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isDeleting = false
    }
}
