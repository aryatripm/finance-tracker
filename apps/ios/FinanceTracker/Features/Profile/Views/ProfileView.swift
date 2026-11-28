import SwiftUI

struct ProfileView: View {
    @Environment(AppState.self) private var appState
    @State private var viewModel: ProfileViewModel
    @State private var isShowingLogoutConfirmation = false
    
    init(viewModel: ProfileViewModel = ProfileViewModel()) {
        _viewModel = State(initialValue: viewModel)
    }
    
    var body: some View {
        NavigationStack {
            List {
                // MARK: - User Info Card
                Section {
                    HStack(spacing: 16) {
                        // Avatar Initials
                        ZStack {
                            Circle()
                                .fill(Color(.tertiarySystemFill))
                                .frame(width: 58, height: 58)
                            
                            Text(avatarInitials)
                                .font(.title3)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                        }
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text(viewModel.user?.username ?? appState.currentUser?.username ?? "User")
                                .font(.headline)
                            
                            if let email = viewModel.user?.email ?? appState.currentUser?.email {
                                Text(email)
                                    .font(.subheadline)
                                    .foregroundStyle(.secondary)
                            }
                            
                            if let roleName = viewModel.user?.role?.name ?? appState.currentUser?.role?.name {
                                Text(roleName)
                                    .font(.caption2)
                                    .fontWeight(.semibold)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 2)
                                    .background(Color(.secondarySystemFill))
                                    .clipShape(Capsule())
                            }
                        }
                    }
                    .padding(.vertical, 6)
                }
                
                // MARK: - App Information
                Section("About") {
                    HStack {
                        Label("App", systemImage: "globe")
                        Spacer()
                        Text("Finance Tracker")
                            .foregroundStyle(.secondary)
                    }
                    
                    HStack {
                        Label("Version", systemImage: "info.circle")
                        Spacer()
                        Text("1.0.0")
                            .foregroundStyle(.secondary)
                    }
                }
                
                // MARK: - Sign Out
                Section {
                    Button(role: .destructive) {
                        isShowingLogoutConfirmation = true
                    } label: {
                        HStack {
                            Spacer()
                            Label("Sign Out", systemImage: "rectangle.portrait.and.arrow.right")
                                .fontWeight(.medium)
                            Spacer()
                        }
                    }
                }
            }
            .listStyle(.insetGrouped)
            .navigationTitle("Profile")
            .refreshable {
                await viewModel.fetchProfile()
            }
            .task {
                await viewModel.fetchProfile()
            }
            .confirmationDialog(
                "Sign Out?",
                isPresented: $isShowingLogoutConfirmation,
                titleVisibility: .visible
            ) {
                Button("Sign Out", role: .destructive) {
                    viewModel.logout(appState: appState)
                }
                Button("Cancel", role: .cancel) {}
            } message: {
                Text("You will be signed out of your account on this device.")
            }
        }
    }
    
    private var avatarInitials: String {
        let name = viewModel.user?.username ?? appState.currentUser?.username ?? "U"
        return String(name.prefix(2)).uppercased()
    }
}

#Preview {
    ProfileView()
        .environment(AppState())
}
