import Foundation

struct WebResponse<T: Decodable>: Decodable {
    let data: T?
    let paging: PagingResponse?
    let errors: String?
    
    init(
        data: T? = nil,
        paging: PagingResponse? = nil,
        errors: String? = nil
    ) {
        self.data = data
        self.paging = paging
        self.errors = errors
    }
}

struct PagingResponse: Decodable {
    let currentPage: Int?
    let totalPage: Int?
    let size: Int?
    let totalItem: Int?
    
    init(
        currentPage: Int? = 0,
        totalPage: Int? = 1,
        size: Int? = 20,
        totalItem: Int? = nil
    ) {
        self.currentPage = currentPage
        self.totalPage = totalPage
        self.size = size
        self.totalItem = totalItem
    }
}
