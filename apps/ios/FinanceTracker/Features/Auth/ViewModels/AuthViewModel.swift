import Foundation
import SwiftUI

@Observable
final class AuthViewModel {
    var username = ""
    var password = ""
    var isLoading = false
    var errorMessage: String?
    
    private let authService: any AuthServiceProtocol
    
    init(authService: any AuthServiceProtocol = DependencyContainer.shared.authService) {
        self.authService = authService
    }
    
    func login(appState: AppState) async {
        guard !username.trimmingCharacters(in: .whitespaces).isEmpty,
              !password.isEmpty else {
            errorMessage = "Username dan password harus diisi."
            return
        }
        
        isLoading = true
        errorMessage = nil
        
        do {
            let request = LoginRequest(
                username: username.trimmingCharacters(in: .whitespaces).lowercased(),
                password: password
            )
            let response = try await authService.login(request: request)
            
            appState.login(token: response.token, refreshToken: response.refreshToken)
            await appState.fetchCurrentUser()
            
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
}
