import SwiftUI

struct RecurringTransactionFormSheet: View {
    @Environment(\.dismiss) private var dismiss
    
    @State private var name: String = ""
    @State private var period: RecurrencePeriod = .MONTHLY
    @State private var frequency: Int = 1
    @State private var startDate: Date = Date()
    @State private var isLoading = false
    @State private var errorMessage: String?
    
    let onCreated: () async -> Void
    private let transactionService: any RecurringTransactionServiceProtocol
    
    init(
        transactionService: any RecurringTransactionServiceProtocol = DependencyContainer.shared.transactionService,
        onCreated: @escaping () async -> Void
    ) {
        self.transactionService = transactionService
        self.onCreated = onCreated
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
                
                Section("Subscription Detail") {
                    TextField("Name (e.g. Netflix, Gym, WiFi)", text: $name)
                    
                    Picker("Period", selection: $period) {
                        ForEach(RecurrencePeriod.allCases) { p in
                            Text(p.displayName).tag(p)
                        }
                    }
                    
                    Stepper("Every \(frequency) \(period.displayName.lowercased())", value: $frequency, in: 1...12)
                    
                    DatePicker("Start Date", selection: $startDate, displayedComponents: .date)
                }
            }
            .navigationTitle("New Recurring")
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
            errorMessage = "Name is required."
            return
        }
        
        isLoading = true
        errorMessage = nil
        
        let request = CreateRecurringTransactionRequest(
            name: trimmedName,
            period: period,
            frequency: frequency,
            startDate: DateUtils.toISO(startDate)
        )
        
        do {
            _ = try await transactionService.createRecurringTransaction(request: request)
            await onCreated()
            dismiss()
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
}
