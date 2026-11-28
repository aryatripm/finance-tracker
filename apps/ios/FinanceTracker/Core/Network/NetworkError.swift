import Foundation

enum NetworkError: LocalizedError {
    case invalidURL
    case unauthorized       // 401 — token expired / invalid
    case forbidden          // 403 — no permission
    case notFound           // 404
    case serverError(String?)  // 500+
    case apiError(String)   // error string from WebResponse.errors
    case decodingError(Error)
    case networkFailure(Error) // no internet, timeout, etc.
    
    var errorDescription: String? {
        switch self {
        case .invalidURL: return "Invalid URL"
        case .unauthorized: return "Session expired. Please login again."
        case .forbidden: return "You don't have permission to perform this action."
        case .notFound: return "Resource not found."
        case .serverError(let msg): return msg ?? "Server error. Please try again later."
        case .apiError(let msg): return msg
        case .decodingError(let err): return "Failed to parse response: \(err.localizedDescription)"
        case .networkFailure(let err):
            let nsError = err as NSError
            if nsError.domain == NSURLErrorDomain && (nsError.code == NSURLErrorCannotConnectToHost || nsError.code == NSURLErrorNetworkConnectionLost || nsError.code == NSURLErrorNotConnectedToInternet) {
                return "Cannot connect to backend server. Please check if your backend is running."
            }
            return "Network error: \(err.localizedDescription)"
        }
    }
}
