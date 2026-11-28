import Foundation

/// Data container for multipart/form-data file uploads
struct FileUploadData: Sendable {
    let data: Data
    let fileName: String
    let mimeType: String
    
    init(data: Data, fileName: String, mimeType: String = "application/octet-stream") {
        self.data = data
        self.fileName = fileName
        self.mimeType = mimeType
    }
}

protocol APIClientProtocol: Sendable {
    func request<T: Decodable>(
        _ endpoint: APIEndpoint,
        body: (any Encodable)?,
        expecting: T.Type
    ) async throws -> T
    
    func requestWithPaging<T: Decodable>(
        _ endpoint: APIEndpoint,
        expecting: T.Type
    ) async throws -> WebResponse<T>
    
    func requestVoid(_ endpoint: APIEndpoint) async throws
    
    func uploadMultipart<T: Decodable>(
        _ endpoint: APIEndpoint,
        files: [FileUploadData],
        fieldName: String,
        expecting: T.Type
    ) async throws -> T
}

extension APIClientProtocol {
    func request<T: Decodable>(
        _ endpoint: APIEndpoint,
        expecting: T.Type
    ) async throws -> T {
        try await request(endpoint, body: nil, expecting: expecting)
    }
    
    func uploadMultipart<T: Decodable>(
        _ endpoint: APIEndpoint,
        files: [FileUploadData],
        expecting: T.Type
    ) async throws -> T {
        try await uploadMultipart(endpoint, files: files, fieldName: "files", expecting: expecting)
    }
}
