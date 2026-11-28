import Foundation

protocol AuthServiceProtocol: Sendable {
    func login(request: LoginRequest) async throws -> LoginResponse
    func getCurrentUser() async throws -> UserResponse
}
