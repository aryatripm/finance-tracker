import SwiftUI

struct LoginView: View {
    @Environment(AppState.self) private var appState
    @State private var viewModel: AuthViewModel
    
    @FocusState private var focusedField: Field?
    
    enum Field { case username, password }
    
    init(viewModel: AuthViewModel = AuthViewModel()) {
        _viewModel = State(initialValue: viewModel)
    }
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 32) {
                    // Logo / Brand
                    VStack(spacing: 8) {
                        Image(systemName: "chart.bar.fill")
                            .font(.system(size: 48))
                            .foregroundStyle(.primary)
                        
                        Text("Finance Tracker")
                            .font(.title)
                            .fontWeight(.bold)
                        
                        Text("Open-Source Personal Finance")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                    }
                    .padding(.top, 60)
                    
                    // Form Fields
                    VStack(spacing: 16) {
                        TextField("Username", text: $viewModel.username)
                            .textFieldStyle(.plain)
                            .cardStyle()
                            .controlSize(.large)
                            .textContentType(.username)
                            .textInputAutocapitalization(.never)
                            .autocorrectionDisabled()
                            .focused($focusedField, equals: .username)
                            .submitLabel(.next)
                            .onSubmit { focusedField = .password }
                        
                        SecureField("Password", text: $viewModel.password)
                            .cardStyle()
                            .textFieldStyle(.plain)
                            .controlSize(.large)
                            .textContentType(.password)
                            .focused($focusedField, equals: .password)
                            .submitLabel(.go)
                            .onSubmit { loginAction() }
                    }
                    
                    // Error Message
                    if let error = viewModel.errorMessage {
                        Text(error)
                            .font(.footnote)
                            .foregroundStyle(Color.statusDestructive)
                            .multilineTextAlignment(.center)
                    }
                    
                    // Login Button
                    Button(action: loginAction) {
                        Group {
                            if viewModel.isLoading {
                                ProgressView()
                            } else {
                                Text("Sign In")
                                    .fontWeight(.semibold)
                            }
                        }
                        .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .controlSize(.large)
                    .disabled(viewModel.isLoading)
                }
                .padding(.horizontal, 24)
            }
            .background(Color.surfaceBackground)
        }
    }
    
    private func loginAction() {
        Task {
            await viewModel.login(appState: appState)
        }
    }
}

#Preview {
    LoginView()
        .environment(AppState())
}
