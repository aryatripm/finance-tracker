import Foundation

protocol DependencyContainerProtocol: Sendable {
    var keychain: any KeychainHelperProtocol { get }
    var apiClient: any APIClientProtocol { get }
    var authService: any AuthServiceProtocol { get }
    var transactionService: any TransactionServiceProtocol { get }
    var assetService: any AssetServiceProtocol { get }
    var profileService: any ProfileServiceProtocol { get }
}

final class DependencyContainer: DependencyContainerProtocol, @unchecked Sendable {
    static var shared: any DependencyContainerProtocol = {
        #if DEBUG
        if ProcessInfo.processInfo.arguments.contains("-MockAuth") ||
           ProcessInfo.processInfo.arguments.contains("-UseMockServices") {
            return MockDependencyContainer()
        }
        #endif
        return DependencyContainer()
    }()
    
    let keychain: any KeychainHelperProtocol
    let apiClient: any APIClientProtocol
    let authService: any AuthServiceProtocol
    let transactionService: any TransactionServiceProtocol
    let assetService: any AssetServiceProtocol
    let profileService: any ProfileServiceProtocol
    
    init(
        keychain: any KeychainHelperProtocol = KeychainHelper.shared,
        apiClient: any APIClientProtocol = APIClient.shared
    ) {
        self.keychain = keychain
        self.apiClient = apiClient
        self.authService = AuthService(apiClient: apiClient)
        self.transactionService = TransactionService(apiClient: apiClient)
        self.assetService = AssetService(apiClient: apiClient)
        self.profileService = ProfileService(apiClient: apiClient)
    }
}

#if DEBUG
final class MockDependencyContainer: DependencyContainerProtocol, @unchecked Sendable {
    let keychain: any KeychainHelperProtocol
    let apiClient: any APIClientProtocol
    let authService: any AuthServiceProtocol
    let transactionService: any TransactionServiceProtocol
    let assetService: any AssetServiceProtocol
    let profileService: any ProfileServiceProtocol
    
    init(
        keychain: any KeychainHelperProtocol = MockKeychainHelper(),
        apiClient: any APIClientProtocol = APIClient.shared,
        authService: any AuthServiceProtocol = MockAuthService(),
        transactionService: any TransactionServiceProtocol = MockTransactionService(),
        assetService: any AssetServiceProtocol = MockAssetService(),
        profileService: any ProfileServiceProtocol = MockProfileService()
    ) {
        self.keychain = keychain
        self.apiClient = apiClient
        self.authService = authService
        self.transactionService = transactionService
        self.assetService = assetService
        self.profileService = profileService
    }
}
#endif
