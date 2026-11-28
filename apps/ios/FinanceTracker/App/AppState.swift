import Foundation
import SwiftUI

@Observable
final class AppState {
    var isAuthenticated: Bool = false
    var currentUser: UserResponse?
    
    private let keychain: any KeychainHelperProtocol
    private let authService: any AuthServiceProtocol
    
    init(
        keychain: any KeychainHelperProtocol = DependencyContainer.shared.keychain,
        authService: any AuthServiceProtocol = DependencyContainer.shared.authService
    ) {
        self.keychain = keychain
        self.authService = authService
        self.isAuthenticated = keychain.read(key: .accessToken) != nil
    }
    
    func login(token: String, refreshToken: String) {
        keychain.save(token, key: .accessToken)
        keychain.save(refreshToken, key: .refreshToken)
        isAuthenticated = true
    }
    
    func logout() {
        keychain.clearAll()
        isAuthenticated = false
        currentUser = nil
    }
    
    func fetchCurrentUser() async {
        do {
            let user = try await authService.getCurrentUser()
            currentUser = user
        } catch {
            if case NetworkError.unauthorized = error {
                logout()
            }
        }
    }
}
