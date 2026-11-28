import SwiftUI

struct MainTabView: View {
    @State private var selectedTab: MainTab = .transaction
    @State private var isShowingCreateTransaction = false
    @State private var isShowingCreateAsset = false
    @State private var homeNavPath = NavigationPath()
    @State private var isMenuBarHiddenByScroll = false
    
    var body: some View {
        ZStack(alignment: .bottom) {
            // Main Content Area
            Group {
                switch selectedTab {
                case .transaction:
                    HomeDashboardView(
                        isShowingCreateTrigger: $isShowingCreateTransaction,
                        navigationPath: $homeNavPath,
                        isMenuBarHidden: $isMenuBarHiddenByScroll
                    )
                case .asset:
                    AssetListView(
                        isShowingCreateTrigger: $isShowingCreateAsset,
                        isMenuBarHidden: $isMenuBarHiddenByScroll
                    )
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            
            // Floating Apple-Style Liquid Glass Menubar
            // Automatically hidden when navigated into a subpage, or when scrolled / at bottom of page
            if selectedTab != .transaction || homeNavPath.isEmpty {
                AppleFloatingMenuBar(
                    selectedTab: $selectedTab,
                    onPlusTapped: {
                        switch selectedTab {
                        case .transaction:
                            isShowingCreateTransaction = true
                        case .asset:
                            isShowingCreateAsset = true
                        }
                    },
                    isHidden: isMenuBarHiddenByScroll
                )
                .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .ignoresSafeArea(.keyboard, edges: .bottom)
        .animation(.spring(response: 0.35, dampingFraction: 0.82), value: homeNavPath.isEmpty)
        .animation(.spring(response: 0.35, dampingFraction: 0.82), value: isMenuBarHiddenByScroll)
    }
}

#Preview {
    MainTabView()
        .environment(AppState())
}
