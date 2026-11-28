import Foundation
import SwiftUI

@Observable
final class AssetFormViewModel {
    var name: String = ""
    var type: AssetType = .STOCK
    var symbol: String = ""
    var quantityString: String = ""
    var purchasePriceString: String = ""
    var currentPriceString: String = ""
    var currency: String = "IDR"
    var purchaseDate: Date = Date()
    var notes: String = ""
    
    var isLoading = false
    var isDeleting = false
    var errorMessage: String?
    var isSuccess = false
    
    let assetToEdit: AssetResponse?
    private let assetService: any AssetServiceProtocol
    
    var isEditing: Bool { assetToEdit != nil }
    
    init(
        assetService: any AssetServiceProtocol = DependencyContainer.shared.assetService,
        asset: AssetResponse? = nil
    ) {
        self.assetService = assetService
        self.assetToEdit = asset
        
        if let asset {
            self.name = asset.name ?? ""
            self.type = asset.type ?? .STOCK
            self.symbol = asset.symbol ?? ""
            self.quantityString = asset.quantity?.description ?? ""
            self.purchasePriceString = asset.purchasePrice?.description ?? ""
            self.currentPriceString = asset.currentPrice?.description ?? ""
            self.currency = asset.currency ?? "IDR"
            self.purchaseDate = DateUtils.parse(asset.purchaseDate) ?? Date()
            self.notes = asset.notes ?? ""
        }
    }
    
    // MARK: - Computed Previews
    
    var quantityDecimal: Decimal {
        let cleaned = quantityString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        return Decimal(string: cleaned) ?? 0
    }
    
    var purchasePriceDecimal: Decimal {
        let cleaned = purchasePriceString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        return Decimal(string: cleaned) ?? 0
    }
    
    var currentPriceDecimal: Decimal {
        let cleaned = currentPriceString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        if cleaned.isEmpty {
            return purchasePriceDecimal
        }
        return Decimal(string: cleaned) ?? purchasePriceDecimal
    }
    
    var totalCostPreview: Decimal {
        quantityDecimal * purchasePriceDecimal
    }
    
    var totalValuePreview: Decimal {
        quantityDecimal * currentPriceDecimal
    }
    
    var profitLossPreview: Decimal {
        totalValuePreview - totalCostPreview
    }
    
    var profitLossPercentagePreview: Double {
        guard totalCostPreview > 0 else { return 0 }
        let costDouble = Double(truncating: totalCostPreview as NSDecimalNumber)
        let plDouble = Double(truncating: profitLossPreview as NSDecimalNumber)
        return (plDouble / costDouble) * 100
    }
    
    func copyPurchasePriceToCurrentPrice() {
        currentPriceString = purchasePriceString
    }
    
    // MARK: - Save & Delete Actions
    
    func save() async {
        let trimmedName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedName.isEmpty else {
            errorMessage = "Asset name is required."
            return
        }
        
        guard quantityDecimal > 0 else {
            errorMessage = "Quantity must be greater than 0."
            return
        }
        
        guard purchasePriceDecimal >= 0 else {
            errorMessage = "Purchase price cannot be negative."
            return
        }
        
        let cleanedCurrent = currentPriceString.replacingOccurrences(of: ",", with: ".").trimmingCharacters(in: .whitespaces)
        let finalCurrentPrice: Decimal? = cleanedCurrent.isEmpty ? nil : Decimal(string: cleanedCurrent)
        
        isLoading = true
        errorMessage = nil
        
        let dateString = DateUtils.toISO(purchaseDate)
        let trimmedSymbol = symbol.trimmingCharacters(in: .whitespacesAndNewlines)
        let trimmedNotes = notes.trimmingCharacters(in: .whitespacesAndNewlines)
        
        do {
            if let existing = assetToEdit {
                let request = UpdateAssetRequest(
                    name: trimmedName,
                    type: type,
                    symbol: trimmedSymbol.isEmpty ? nil : trimmedSymbol.uppercased(),
                    quantity: quantityDecimal,
                    purchasePrice: purchasePriceDecimal,
                    currentPrice: finalCurrentPrice ?? purchasePriceDecimal,
                    currency: currency,
                    purchaseDate: dateString,
                    notes: trimmedNotes.isEmpty ? nil : trimmedNotes
                )
                _ = try await assetService.updateAsset(id: existing.id, request: request)
            } else {
                let request = CreateAssetRequest(
                    name: trimmedName,
                    type: type,
                    symbol: trimmedSymbol.isEmpty ? nil : trimmedSymbol.uppercased(),
                    quantity: quantityDecimal,
                    purchasePrice: purchasePriceDecimal,
                    currentPrice: finalCurrentPrice,
                    currency: currency,
                    purchaseDate: dateString,
                    notes: trimmedNotes.isEmpty ? nil : trimmedNotes
                )
                _ = try await assetService.createAsset(request: request)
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
        guard let existing = assetToEdit else { return }
        isDeleting = true
        errorMessage = nil
        
        do {
            try await assetService.deleteAsset(id: existing.id)
            isSuccess = true
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isDeleting = false
    }
}
