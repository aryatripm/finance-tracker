import Foundation

final class ProfileService: ProfileServiceProtocol, Sendable {
    private let apiClient: any APIClientProtocol
    
    init(apiClient: any APIClientProtocol = APIClient.shared) {
        self.apiClient = apiClient
    }
    
    func getProfile() async throws -> UserResponse {
        try await apiClient.request(.currentProfile(), expecting: UserResponse.self)
    }
}
