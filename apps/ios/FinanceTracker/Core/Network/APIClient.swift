import Foundation

final class APIClient: APIClientProtocol, @unchecked Sendable {
    
    static let shared = APIClient()
    
    static var baseURL: String = {
        if let envURL = ProcessInfo.processInfo.environment["API_BASE_URL"], !envURL.isEmpty {
            return envURL
        }
        if let plistURL = Bundle.main.object(forInfoDictionaryKey: "API_BASE_URL") as? String, !plistURL.isEmpty {
            return plistURL
        }
        return "http://localhost:3001/api/v1"
    }()
    
    private let session: URLSession
    private let decoder: JSONDecoder
    private let encoder: JSONEncoder
    private let keychain: any KeychainHelperProtocol
    
    init(
        session: URLSession = {
            let config = URLSessionConfiguration.default
            config.timeoutIntervalForRequest = 30
            return URLSession(configuration: config)
        }(),
        keychain: any KeychainHelperProtocol = KeychainHelper.shared
    ) {
        self.session = session
        self.decoder = JSONDecoder()
        self.encoder = JSONEncoder()
        self.keychain = keychain
    }
    
    /// Generic request that returns the unwrapped `data` from WebResponse<T>
    nonisolated func request<T: Decodable>(
        _ endpoint: APIEndpoint,
        body: (any Encodable)? = nil,
        expecting: T.Type
    ) async throws -> T {
        let (data, httpResponse) = try await executeRequest(endpoint, body: body)
        return try await MainActor.run {
            try handleResponse(data, httpResponse: httpResponse)
        }
    }
    
    /// Request that returns WebResponse (includes paging info)
    nonisolated func requestWithPaging<T: Decodable>(
        _ endpoint: APIEndpoint,
        expecting: T.Type
    ) async throws -> WebResponse<T> {
        let (data, httpResponse) = try await executeRequest(endpoint)
        return try await MainActor.run {
            try handleFullResponse(data, httpResponse: httpResponse)
        }
    }
    
    /// Fire-and-forget request (e.g., DELETE) that returns WebResponse<String> or empty
    nonisolated func requestVoid(_ endpoint: APIEndpoint) async throws {
        let _: String = try await request(endpoint, expecting: String.self)
    }
    
    /// Multipart form data upload (e.g., for import bank statement files)
    nonisolated func uploadMultipart<T: Decodable>(
        _ endpoint: APIEndpoint,
        files: [FileUploadData],
        fieldName: String = "files",
        expecting: T.Type
    ) async throws -> T {
        let (data, httpResponse) = try await executeMultipartRequest(endpoint, files: files, fieldName: fieldName)
        return try await MainActor.run {
            try handleResponse(data, httpResponse: httpResponse)
        }
    }
    
    // MARK: - Core Execution with 401 Auto-Retry
    
    private func executeRequest(
        _ endpoint: APIEndpoint,
        body: (any Encodable)? = nil
    ) async throws -> (Data, HTTPURLResponse) {
        let urlRequest = try buildRequest(endpoint, body: body)
        
        do {
            let (data, response) = try await session.data(for: urlRequest)
            guard let httpResponse = response as? HTTPURLResponse else {
                throw NetworkError.networkFailure(
                    NSError(domain: "APIClient", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid response"])
                )
            }
            
            // Handle 401 with automatic token refresh (single retry)
            if httpResponse.statusCode == 401 {
                let refreshed = await refreshTokenIfPossible()
                if refreshed {
                    let retryRequest = try buildRequest(endpoint, body: body)
                    let (retryData, retryResponse) = try await session.data(for: retryRequest)
                    guard let retryHTTP = retryResponse as? HTTPURLResponse else {
                        throw NetworkError.networkFailure(
                            NSError(domain: "APIClient", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid retry response"])
                        )
                    }
                    return (retryData, retryHTTP)
                } else {
                    throw NetworkError.unauthorized
                }
            }
            
            return (data, httpResponse)
        } catch let error as NetworkError {
            throw error
        } catch {
            throw NetworkError.networkFailure(error)
        }
    }
    
    private func executeMultipartRequest(
        _ endpoint: APIEndpoint,
        files: [FileUploadData],
        fieldName: String
    ) async throws -> (Data, HTTPURLResponse) {
        let (urlRequest, _) = try buildMultipartRequest(endpoint, files: files, fieldName: fieldName)
        
        do {
            let (data, response) = try await session.data(for: urlRequest)
            guard let httpResponse = response as? HTTPURLResponse else {
                throw NetworkError.networkFailure(
                    NSError(domain: "APIClient", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid response"])
                )
            }
            
            if httpResponse.statusCode == 401 {
                let refreshed = await refreshTokenIfPossible()
                if refreshed {
                    let (retryRequest, _) = try buildMultipartRequest(endpoint, files: files, fieldName: fieldName)
                    let (retryData, retryResponse) = try await session.data(for: retryRequest)
                    guard let retryHTTP = retryResponse as? HTTPURLResponse else {
                        throw NetworkError.networkFailure(
                            NSError(domain: "APIClient", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid retry response"])
                        )
                    }
                    return (retryData, retryHTTP)
                } else {
                    throw NetworkError.unauthorized
                }
            }
            
            return (data, httpResponse)
        } catch let error as NetworkError {
            throw error
        } catch {
            throw NetworkError.networkFailure(error)
        }
    }
    
    // MARK: - Private Helpers
    
    private func buildRequest(
        _ endpoint: APIEndpoint,
        body: (any Encodable)? = nil
    ) throws -> URLRequest {
        guard var components = URLComponents(string: Self.baseURL + endpoint.path) else {
            throw NetworkError.invalidURL
        }
        components.queryItems = endpoint.queryItems
        
        guard let url = components.url else {
            throw NetworkError.invalidURL
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = endpoint.method.rawValue
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        
        if let token = keychain.read(key: .accessToken) {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        
        if let body {
            request.httpBody = try encoder.encode(body)
        }
        
        return request
    }
    
    private func buildMultipartRequest(
        _ endpoint: APIEndpoint,
        files: [FileUploadData],
        fieldName: String
    ) throws -> (URLRequest, String) {
        guard var components = URLComponents(string: Self.baseURL + endpoint.path) else {
            throw NetworkError.invalidURL
        }
        components.queryItems = endpoint.queryItems
        
        guard let url = components.url else {
            throw NetworkError.invalidURL
        }
        
        let boundary = "Boundary-\(UUID().uuidString)"
        var request = URLRequest(url: url)
        request.httpMethod = endpoint.method.rawValue
        request.setValue("multipart/form-data; boundary=\(boundary)", forHTTPHeaderField: "Content-Type")
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        
        if let token = keychain.read(key: .accessToken) {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        
        var body = Data()
        for file in files {
            body.append("--\(boundary)\r\n".data(using: .utf8)!)
            body.append("Content-Disposition: form-data; name=\"\(fieldName)\"; filename=\"\(file.fileName)\"\r\n".data(using: .utf8)!)
            body.append("Content-Type: \(file.mimeType)\r\n\r\n".data(using: .utf8)!)
            body.append(file.data)
            body.append("\r\n".data(using: .utf8)!)
        }
        body.append("--\(boundary)--\r\n".data(using: .utf8)!)
        request.httpBody = body
        
        return (request, boundary)
    }
    
    private func handleResponse<T: Decodable>(
        _ data: Data,
        httpResponse: HTTPURLResponse
    ) throws -> T {
        switch httpResponse.statusCode {
        case 200...299:
            let webResponse = try decoder.decode(WebResponse<T>.self, from: data)
            if let errors = webResponse.errors {
                throw NetworkError.apiError(errors)
            }
            guard let result = webResponse.data else {
                throw NetworkError.apiError("No data in response")
            }
            return result
        case 401:
            throw NetworkError.unauthorized
        case 403:
            throw NetworkError.forbidden
        case 404:
            throw NetworkError.notFound
        default:
            if let errors = parseErrorMessage(from: data) {
                throw NetworkError.serverError(errors)
            }
            throw NetworkError.serverError("HTTP \(httpResponse.statusCode)")
        }
    }
    
    private func handleFullResponse<T: Decodable>(
        _ data: Data,
        httpResponse: HTTPURLResponse
    ) throws -> WebResponse<T> {
        switch httpResponse.statusCode {
        case 200...299:
            let webResponse = try decoder.decode(WebResponse<T>.self, from: data)
            if let errors = webResponse.errors {
                throw NetworkError.apiError(errors)
            }
            return webResponse
        case 401:
            throw NetworkError.unauthorized
        case 403:
            throw NetworkError.forbidden
        case 404:
            throw NetworkError.notFound
        default:
            if let errors = parseErrorMessage(from: data) {
                throw NetworkError.serverError(errors)
            }
            throw NetworkError.serverError("HTTP \(httpResponse.statusCode)")
        }
    }
    
    private func parseErrorMessage(from data: Data) -> String? {
        if let webResponse = try? decoder.decode(WebResponse<String>.self, from: data),
           let errors = webResponse.errors {
            return errors
        }
        return nil
    }
    
    private func refreshTokenIfPossible() async -> Bool {
        guard let refreshToken = keychain.read(key: .refreshToken) else {
            return false
        }
        
        guard let url = URL(string: Self.baseURL + "/auth/refresh-token") else {
            return false
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.setValue("Bearer \(refreshToken)", forHTTPHeaderField: "Authorization")
        
        do {
            let (data, response) = try await session.data(for: request)
            guard let httpResponse = response as? HTTPURLResponse,
                  (200...299).contains(httpResponse.statusCode) else {
                return false
            }
            let webResponse = try decoder.decode(WebResponse<LoginResponse>.self, from: data)
            if let loginData = webResponse.data {
                keychain.save(loginData.token, key: .accessToken)
                keychain.save(loginData.refreshToken, key: .refreshToken)
                return true
            }
            return false
        } catch {
            return false
        }
    }
}
