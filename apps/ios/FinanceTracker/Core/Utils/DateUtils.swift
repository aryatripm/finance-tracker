import Foundation

struct DateUtils {
    
    /// ISO 8601 date-only format used by backend LocalDate (e.g., "2026-11-06")
    private static let isoDateFormatter: DateFormatter = {
        let fmt = DateFormatter()
        fmt.dateFormat = "yyyy-MM-dd"
        fmt.locale = Locale(identifier: "en_US_POSIX")
        fmt.timeZone = TimeZone.current
        return fmt
    }()
    
    /// Display formatter: "6 Nov 2026"
    private static let displayFormatter: DateFormatter = {
        let fmt = DateFormatter()
        fmt.dateFormat = "d MMM yyyy"
        fmt.locale = Locale(identifier: "en_US_POSIX")
        return fmt
    }()
    
    /// Parse "2026-11-06" or ISO8601 string to Date
    static func parse(_ dateString: String?) -> Date? {
        guard let str = dateString?.trimmingCharacters(in: .whitespacesAndNewlines), !str.isEmpty else { return nil }
        if let d = isoDateFormatter.date(from: str) {
            return d
        }
        // Try ISO8601Formatter (for timestamp format e.g. 2026-11-06T00:00:00Z)
        let iso8601 = ISO8601DateFormatter()
        if let d = iso8601.date(from: str) {
            return d
        }
        // Try standard format with time
        let fmt = DateFormatter()
        fmt.dateFormat = "yyyy-MM-dd'T'HH:mm:ss"
        fmt.locale = Locale(identifier: "en_US_POSIX")
        return fmt.date(from: str)
    }
    
    static func parseISO(_ dateString: String?) -> Date? {
        parse(dateString)
    }
    
    /// Format Date to "2026-11-06" for sending to backend
    static func toISO(_ date: Date) -> String {
        isoDateFormatter.string(from: date)
    }
    
    /// Format Date to "6 Nov 2026" for display
    static func toDisplay(_ date: Date) -> String {
        displayFormatter.string(from: date)
    }
    
    /// Format date string from backend to display string
    static func formatDisplay(_ dateString: String?) -> String {
        guard let date = parse(dateString) else { return "-" }
        return toDisplay(date)
    }
    
    /// Format date string to relative title: "Today, 14 Nov 2026", "Yesterday, 13 Nov 2026", or "12 Nov 2026"
    static func formatRelativeDisplay(_ dateString: String?) -> String {
        guard let date = parse(dateString) else { return dateString ?? "-" }
        let calendar = Calendar.current
        if calendar.isDateInToday(date) {
            return "Today, \(toDisplay(date))"
        } else if calendar.isDateInYesterday(date) {
            return "Yesterday, \(toDisplay(date))"
        } else {
            return toDisplay(date)
        }
    }
}
