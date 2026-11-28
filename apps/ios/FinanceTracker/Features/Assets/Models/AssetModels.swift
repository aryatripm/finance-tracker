import Foundation

// MARK: - Asset Type Enum
enum AssetType: String, Codable, CaseIterable, Identifiable {
    case STOCK, FOREX, CRYPTO, PROPERTY, VEHICLE, GOLD, CASH, BOND, MUTUAL_FUND, OTHER
    
    var id: String { rawValue }
    
    var displayName: String {
        switch self {
        case .STOCK: return "Stock"
        case .FOREX: return "Forex"
        case .CRYPTO: return "Crypto"
        case .PROPERTY: return "Property"
        case .VEHICLE: return "Vehicle"
        case .GOLD: return "Gold"
        case .CASH: return "Cash"
        case .BOND: return "Bond"
        case .MUTUAL_FUND: return "Mutual Fund"
        case .OTHER: return "Other"
        }
    }
    
    var iconName: String {
        switch self {
        case .STOCK: return "chart.line.uptrend.xyaxis"
        case .FOREX: return "dollarsign.arrow.circlepath"
        case .CRYPTO: return "bitcoinsign.circle"
        case .PROPERTY: return "house.fill"
        case .VEHICLE: return "car.fill"
        case .GOLD: return "diamond.fill"
        case .CASH: return "banknote"
        case .BOND: return "doc.text.fill"
        case .MUTUAL_FUND: return "chart.pie.fill"
        case .OTHER: return "ellipsis.circle"
        }
    }
}

// MARK: - Asset Response
struct AssetResponse: Decodable, Identifiable {
    let id: Int
    let name: String?
    let type: AssetType?
    let symbol: String?
    let quantity: Decimal?
    let purchasePrice: Decimal?
    let currentPrice: Decimal?
    let currency: String?
    let purchaseDate: String?     // "2026-01-15"
    let notes: String?
    
    // Computed by backend
    let totalCost: Decimal?
    let totalValue: Decimal?
    let profitLoss: Decimal?
    let profitLossPercentage: Decimal?
    
    var isProfitable: Bool { (profitLoss ?? 0) >= 0 }
    
    init(
        id: Int,
        name: String? = nil,
        type: AssetType? = nil,
        symbol: String? = nil,
        quantity: Decimal? = nil,
        purchasePrice: Decimal? = nil,
        currentPrice: Decimal? = nil,
        currency: String? = "IDR",
        purchaseDate: String? = nil,
        notes: String? = nil,
        totalCost: Decimal? = nil,
        totalValue: Decimal? = nil,
        profitLoss: Decimal? = nil,
        profitLossPercentage: Decimal? = nil,
        createdBy: String? = nil,
        createdDate: String? = nil,
        lastModifiedBy: String? = nil,
        lastModifiedDate: String? = nil
    ) {
        self.id = id
        self.name = name
        self.type = type
        self.symbol = symbol
        self.quantity = quantity
        self.purchasePrice = purchasePrice
        self.currentPrice = currentPrice
        self.currency = currency
        self.purchaseDate = purchaseDate
        self.notes = notes
        self.totalCost = totalCost
        self.totalValue = totalValue
        self.profitLoss = profitLoss
        self.profitLossPercentage = profitLossPercentage
    }
}

// MARK: - Asset Summary
struct AssetSummaryResponse: Decodable {
    let totalCost: Decimal?
    let totalValue: Decimal?
    let totalProfitLoss: Decimal?
    let totalProfitLossPercentage: Decimal?
    let breakdown: [AssetTypeBreakdown]?
    
    init(
        totalCost: Decimal? = nil,
        totalValue: Decimal? = nil,
        totalProfitLoss: Decimal? = nil,
        totalProfitLossPercentage: Decimal? = nil,
        breakdown: [AssetTypeBreakdown]? = nil
    ) {
        self.totalCost = totalCost
        self.totalValue = totalValue
        self.totalProfitLoss = totalProfitLoss
        self.totalProfitLossPercentage = totalProfitLossPercentage
        self.breakdown = breakdown
    }
}

struct AssetTypeBreakdown: Decodable, Identifiable {
    let type: AssetType?
    let count: Int?
    let totalCost: Decimal?
    let totalValue: Decimal?
    let profitLoss: Decimal?
    
    var id: String { type?.rawValue ?? UUID().uuidString }
    
    init(
        type: AssetType? = nil,
        count: Int? = nil,
        totalCost: Decimal? = nil,
        totalValue: Decimal? = nil,
        profitLoss: Decimal? = nil
    ) {
        self.type = type
        self.count = count
        self.totalCost = totalCost
        self.totalValue = totalValue
        self.profitLoss = profitLoss
    }
}

// MARK: - Create / Update Requests
struct CreateAssetRequest: Encodable {
    let name: String
    let type: AssetType
    let symbol: String?
    let quantity: Decimal
    let purchasePrice: Decimal
    let currentPrice: Decimal?
    let currency: String?
    let purchaseDate: String?
    let notes: String?
}

struct UpdateAssetRequest: Encodable {
    let name: String?
    let type: AssetType?
    let symbol: String?
    let quantity: Decimal?
    let purchasePrice: Decimal?
    let currentPrice: Decimal?
    let currency: String?
    let purchaseDate: String?
    let notes: String?
}
