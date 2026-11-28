import Foundation

final class AuthService: AuthServiceProtocol, Sendable {
    private let apiClient: any APIClientProtocol
    
    init(apiClient: any APIClientProtocol = APIClient.shared) {
        self.apiClient = apiClient
    }
    
    func login(request: LoginRequest) async throws -> LoginResponse {
        try await apiClient.request(.login(), body: request, expecting: LoginResponse.self)
    }
    
    func getCurrentUser() async throws -> UserResponse {
        try await apiClient.request(.currentProfile(), expecting: UserResponse.self)
    }
}
