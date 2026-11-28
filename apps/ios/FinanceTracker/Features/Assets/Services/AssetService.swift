import Foundation

final class AssetService: AssetServiceProtocol, Sendable {
    private let apiClient: any APIClientProtocol
    
    init(apiClient: any APIClientProtocol = APIClient.shared) {
        self.apiClient = apiClient
    }
    
    /// Mengambil ringkasan ringkas portofolio aset
    func getSummary() async throws -> AssetSummaryResponse {
        try await apiClient.request(.assetSummary(), expecting: AssetSummaryResponse.self)
    }
    
    /// Mengambil daftar aset dengan pagination & filter
    func listAssets(page: Int, size: Int = 20, filter: String = "", sort: String = "id desc") async throws -> WebResponse<[AssetResponse]> {
        try await apiClient.requestWithPaging(
            .listAssets(page: page, size: size, filter: filter, sort: sort),
            expecting: [AssetResponse].self
        )
    }
    
    /// Mengambil detail satu aset berdasarkan ID
    func getAsset(id: Int) async throws -> AssetResponse {
        try await apiClient.request(.getAsset(id: id), expecting: AssetResponse.self)
    }
    
    /// Membuat pencatatan aset baru
    func createAsset(request: CreateAssetRequest) async throws -> AssetResponse {
        try await apiClient.request(.createAsset(), body: request, expecting: AssetResponse.self)
    }
    
    /// Memperbarui aset yang sudah ada
    func updateAsset(id: Int, request: UpdateAssetRequest) async throws -> AssetResponse {
        try await apiClient.request(.updateAsset(id: id), body: request, expecting: AssetResponse.self)
    }
    
    /// Menghapus aset berdasarkan ID
    func deleteAsset(id: Int) async throws {
        try await apiClient.requestVoid(.deleteAsset(id: id))
    }
}
