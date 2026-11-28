import Foundation

protocol AssetServiceProtocol: Sendable {
    func getSummary() async throws -> AssetSummaryResponse
    func listAssets(page: Int, size: Int, filter: String, sort: String) async throws -> WebResponse<[AssetResponse]>
    func getAsset(id: Int) async throws -> AssetResponse
    func createAsset(request: CreateAssetRequest) async throws -> AssetResponse
    func updateAsset(id: Int, request: UpdateAssetRequest) async throws -> AssetResponse
    func deleteAsset(id: Int) async throws
}

extension AssetServiceProtocol {
    func listAssets(page: Int, size: Int = 20, filter: String = "", sort: String = "id desc") async throws -> WebResponse<[AssetResponse]> {
        try await listAssets(page: page, size: size, filter: filter, sort: sort)
    }
}
