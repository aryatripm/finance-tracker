import SwiftUI

struct AssetFormSheet: View {
    @Environment(\.dismiss) private var dismiss
    @State private var viewModel: AssetFormViewModel
    
    let onSaveSuccess: () -> Void
    
    init(
        assetService: any AssetServiceProtocol = DependencyContainer.shared.assetService,
        asset: AssetResponse? = nil,
        onSaveSuccess: @escaping () -> Void
    ) {
        _viewModel = State(initialValue: AssetFormViewModel(
            assetService: assetService,
            asset: asset
        ))
        self.onSaveSuccess = onSaveSuccess
    }
    
    @State private var isShowingDeleteDialog = false
    
    var body: some View {
        NavigationStack {
            Form {
                // MARK: - Basic Information
                Section("Basic Information") {
                    TextField("Asset Name (e.g. Apple Inc.)", text: $viewModel.name)
                    
                    Picker("Asset Type", selection: $viewModel.type) {
                        ForEach(AssetType.allCases) { type in
                            Label(type.displayName, systemImage: type.iconName)
                                .tag(type)
                        }
                    }
                    
                    TextField("Symbol / Ticker (e.g. AAPL, BTC)", text: $viewModel.symbol)
                        .textInputAutocapitalization(.characters)
                }
                
                // MARK: - Quantity & Price
                Section("Quantity & Price") {
                    HStack {
                        Text("Quantity")
                        Spacer()
                        TextField("0", text: $viewModel.quantityString)
                            .keyboardType(.decimalPad)
                            .multilineTextAlignment(.trailing)
                    }
                    
                    HStack {
                        Text("Purchase Price / Unit")
                        Spacer()
                        TextField("0", text: $viewModel.purchasePriceString)
                            .keyboardType(.decimalPad)
                            .multilineTextAlignment(.trailing)
                    }
                    
                    VStack(alignment: .leading, spacing: 6) {
                        HStack {
                            Text("Current Price / Unit")
                            Spacer()
                            TextField("Optional", text: $viewModel.currentPriceString)
                                .keyboardType(.decimalPad)
                                .multilineTextAlignment(.trailing)
                        }
                        
                        Button {
                            viewModel.copyPurchasePriceToCurrentPrice()
                        } label: {
                            Text("Same as Purchase Price")
                                .font(.caption2)
                                .foregroundStyle(Color.accentColor)
                        }
                        .buttonStyle(.plain)
                    }
                    
                    Picker("Currency", selection: $viewModel.currency) {
                        Text("IDR (Rupiah)").tag("IDR")
                        Text("USD (Dollar)").tag("USD")
                    }
                }
                
                // MARK: - Date & Notes
                Section("Additional Details") {
                    DatePicker("Purchase Date", selection: $viewModel.purchaseDate, displayedComponents: .date)
                    
                    TextField("Notes (optional)", text: $viewModel.notes)
                }
                
                // MARK: - Live Estimated Valuation
                if viewModel.quantityDecimal > 0 && viewModel.purchasePriceDecimal > 0 {
                    Section("Estimated Valuation") {
                        HStack {
                            Text("Total Cost")
                                .foregroundStyle(.secondary)
                            Spacer()
                            Text(CurrencyFormatter.formatIDR(viewModel.totalCostPreview))
                                .fontWeight(.medium)
                        }
                        
                        HStack {
                            Text("Current Value")
                                .foregroundStyle(.secondary)
                            Spacer()
                            Text(CurrencyFormatter.formatIDR(viewModel.totalValuePreview))
                                .fontWeight(.medium)
                        }
                        
                        HStack {
                            Text("Estimated Return")
                                .foregroundStyle(.secondary)
                            Spacer()
                            Text("\(CurrencyFormatter.formatSignedIDR(viewModel.profitLossPreview)) (\(String(format: "%.1f", viewModel.profitLossPercentagePreview))%)")
                                .fontWeight(.semibold)
                                .foregroundStyle(viewModel.profitLossPreview >= 0 ? Color.statusSuccess : Color.statusDestructive)
                        }
                    }
                }
                
                // MARK: - Error Message
                if let error = viewModel.errorMessage {
                    Section {
                        Text(error)
                            .font(.footnote)
                            .foregroundStyle(Color.statusDestructive)
                    }
                }
                
                // MARK: - Delete Button (Edit Mode)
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
                                    Text("Delete Asset")
                                        .fontWeight(.medium)
                                }
                                Spacer()
                            }
                        }
                        .disabled(viewModel.isLoading || viewModel.isDeleting)
                    }
                }
            }
            .navigationTitle(viewModel.isEditing ? "Edit Asset" : "Add Asset")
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
                    .disabled(viewModel.isLoading || viewModel.name.isEmpty || viewModel.quantityString.isEmpty || viewModel.purchasePriceString.isEmpty)
                }
            }
            .confirmationDialog("Delete This Asset?", isPresented: $isShowingDeleteDialog, titleVisibility: .visible) {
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
                Text("This asset record will be removed from your portfolio.")
            }
        }
    }
}
