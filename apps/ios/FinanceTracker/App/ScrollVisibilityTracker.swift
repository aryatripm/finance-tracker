import SwiftUI

// MARK: - Preference Keys for Scroll Tracking

struct ScrollOffsetPreferenceKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value = nextValue()
    }
}

struct ContentHeightPreferenceKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value = nextValue()
    }
}

struct ContainerHeightPreferenceKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value = nextValue()
    }
}

// MARK: - Scroll Visibility Modifier

struct ScrollVisibilityModifier: ViewModifier {
    @Binding var isHidden: Bool
    let coordinateSpace: String
    
    @State private var lastOffset: CGFloat = 0
    @State private var containerHeight: CGFloat = 0
    @State private var contentHeight: CGFloat = 0
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    
    func body(content: Content) -> some View {
        content
            .coordinateSpace(name: coordinateSpace)
            .background(
                GeometryReader { proxy in
                    Color.clear
                        .preference(
                            key: ContainerHeightPreferenceKey.self,
                            value: proxy.size.height
                        )
                }
            )
            .onPreferenceChange(ContainerHeightPreferenceKey.self) { height in
                containerHeight = height
            }
            .onPreferenceChange(ScrollOffsetPreferenceKey.self) { offset in
                handleOffsetChange(offset)
            }
            .onPreferenceChange(ContentHeightPreferenceKey.self) { height in
                contentHeight = height
            }
    }
    
    private func handleOffsetChange(_ offset: CGFloat) {
        // If VoiceOver is active, keep controls accessible
        if UIAccessibility.isVoiceOverRunning {
            updateHidden(false)
            lastOffset = offset
            return
        }
        
        // 1. Near the top -> always show
        if offset >= -20 {
            updateHidden(false)
            lastOffset = offset
            return
        }
        
        // 2. Reached bottom edge of the page ("sudah sampai ujung halaman paling bawah")
        if containerHeight > 0 && contentHeight > containerHeight {
            let distanceFromBottom = (contentHeight + offset) - containerHeight
            if distanceFromBottom <= 40 {
                updateHidden(true)
                lastOffset = offset
                return
            }
        }
        
        // 3. Directional scroll detection
        let delta = offset - lastOffset
        if delta < -10 {
            // Scrolling down -> hide
            updateHidden(true)
        } else if delta > 10 {
            // Scrolling up -> show
            updateHidden(false)
        }
        
        lastOffset = offset
    }
    
    private func updateHidden(_ hidden: Bool) {
        guard isHidden != hidden else { return }
        if reduceMotion {
            isHidden = hidden
        } else {
            withAnimation(.spring(response: 0.32, dampingFraction: 0.82)) {
                isHidden = hidden
            }
        }
    }
}

// MARK: - View Extensions

extension View {
    /// Attach to the inner VStack inside ScrollView to report its scroll position and content height.
    func reportScrollMetrics(coordinateSpace: String) -> some View {
        self.background(
            GeometryReader { proxy in
                Color.clear
                    .preference(
                        key: ScrollOffsetPreferenceKey.self,
                        value: proxy.frame(in: .named(coordinateSpace)).minY
                    )
                    .preference(
                        key: ContentHeightPreferenceKey.self,
                        value: proxy.size.height
                    )
            }
        )
    }
    
    /// Attach to ScrollView to monitor scroll direction and bottom reached state.
    func trackScrollVisibility(
        isHidden: Binding<Bool>,
        coordinateSpace: String = "ScrollSpace"
    ) -> some View {
        self.modifier(ScrollVisibilityModifier(
            isHidden: isHidden,
            coordinateSpace: coordinateSpace
        ))
    }
}
