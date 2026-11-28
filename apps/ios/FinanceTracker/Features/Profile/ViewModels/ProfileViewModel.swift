import Foundation
import SwiftUI

@Observable
final class ProfileViewModel {
    var user: UserResponse?
    var isLoading = false
    var errorMessage: String?
    
    private let profileService: any ProfileServiceProtocol
    
    init(profileService: any ProfileServiceProtocol = DependencyContainer.shared.profileService) {
        self.profileService = profileService
    }
    
    func fetchProfile() async {
        isLoading = true
        errorMessage = nil
        
        do {
            let response = try await profileService.getProfile()
            self.user = response
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    func logout(appState: AppState) {
        appState.logout()
    }
}
