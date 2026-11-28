import Foundation

protocol KeychainHelperProtocol: Sendable {
    func save(_ value: String, key: KeychainHelper.Key)
    func read(key: KeychainHelper.Key) -> String?
    func delete(key: KeychainHelper.Key)
    func clearAll()
}
