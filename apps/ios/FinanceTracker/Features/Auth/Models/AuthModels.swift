import Foundation

// MARK: - Login
struct LoginRequest: Encodable {
    let username: String
    let password: String
}

struct LoginResponse: Decodable {
    let token: String
    let refreshToken: String
}

// MARK: - User Profile
struct UserResponse: Decodable, Identifiable {
    let id: String
    let username: String
    let email: String?
    let role: RoleResponse?
    let roles: [RoleResponse]?
    
    init(
        id: String,
        username: String,
        email: String? = nil,
        role: RoleResponse? = nil,
        roles: [RoleResponse]? = nil
    ) {
        self.id = id
        self.username = username
        self.email = email
        self.role = role
        self.roles = roles
    }
}

struct RoleResponse: Decodable, Identifiable {
    let id: Int
    let name: String
}
