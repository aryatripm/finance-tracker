import Foundation

struct CurrencyFormatter {
    
    static let idr: NumberFormatter = {
        let fmt = NumberFormatter()
        fmt.numberStyle = .currency
        fmt.locale = Locale(identifier: "id_ID")
        fmt.maximumFractionDigits = 0
        return fmt
    }()
    
    static let plain: NumberFormatter = {
        let fmt = NumberFormatter()
        fmt.numberStyle = .decimal
        fmt.locale = Locale(identifier: "id_ID")
        fmt.maximumFractionDigits = 2
        return fmt
    }()
    
    /// Format a Decimal to IDR string, e.g. "Rp1.500.000"
    static func formatIDR(_ value: Decimal) -> String {
        idr.string(from: value as NSDecimalNumber) ?? "Rp0"
    }
    
    /// Format a Decimal with +/- sign and color-ready prefix
    static func formatSignedIDR(_ value: Decimal) -> String {
        let prefix = value >= 0 ? "+" : ""
        return prefix + formatIDR(value)
    }
    
    /// Parse backend amount string (e.g. "1500000" or "1500000.50") to Decimal
    static func parse(_ amountString: String?) -> Decimal {
        guard let str = amountString else { return 0 }
        return Decimal(string: str) ?? 0
    }
    
    /// Format Decimal to compact string e.g. "15M", "2.5M", "500K", "0"
    static func formatCompact(_ value: Decimal) -> String {
        let num = Double(truncating: value as NSDecimalNumber)
        let absNum = abs(num)
        let sign = num < 0 ? "-" : ""
        
        if absNum >= 1_000_000_000 {
            let formatted = String(format: "%.1fB", absNum / 1_000_000_000).replacingOccurrences(of: ".0B", with: "B")
            return sign + formatted
        } else if absNum >= 1_000_000 {
            let formatted = String(format: "%.1fM", absNum / 1_000_000).replacingOccurrences(of: ".0M", with: "M")
            return sign + formatted
        } else if absNum >= 1_000 {
            let formatted = String(format: "%.0fK", absNum / 1_000)
            return sign + formatted
        } else {
            return sign + String(format: "%.0f", absNum)
        }
    }
}
