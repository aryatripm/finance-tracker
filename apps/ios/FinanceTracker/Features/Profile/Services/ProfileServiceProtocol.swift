import Foundation

protocol ProfileServiceProtocol: Sendable {
    func getProfile() async throws -> UserResponse
}
