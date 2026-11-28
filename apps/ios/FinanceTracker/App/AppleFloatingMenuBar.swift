import SwiftUI

enum MainTab: String, CaseIterable, Identifiable {
    case transaction = "Transaction"
    case asset = "Asset"
    
    var id: String { rawValue }
    
    var iconName: String {
        switch self {
        case .transaction:
            return "arrow.left.arrow.right"
        case .asset:
            return "building.columns.fill"
        }
    }
}

// MARK: - Pressable Button Style for Glass Components

struct GlassTapButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.94 : 1.0)
            .opacity(configuration.isPressed ? 0.88 : 1.0)
            .animation(.spring(response: 0.25, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

// MARK: - Reusable Apple Liquid Glass Floating Add Button

struct FloatingAddButton: View {
    let action: () -> Void
    var accessibilityLabelText: String = "Create new"
    var isHidden: Bool = false
    
    @Environment(\.colorScheme) private var colorScheme
    @ScaledMetric(relativeTo: .title3) private var iconSize: CGFloat = 22
    
    var body: some View {
        Button {
            UIImpactFeedbackGenerator(style: .medium).impactOccurred()
            action()
        } label: {
            ZStack {
                Circle()
                    .fill(.ultraThinMaterial)
                    .overlay {
                        Circle()
                            .fill(
                                LinearGradient(
                                    colors: colorScheme == .dark
                                        ? [Color.white.opacity(0.09), Color.white.opacity(0.02)]
                                        : [Color.white.opacity(0.50), Color.white.opacity(0.14)],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                    }
                    .overlay {
                        Circle()
                            .strokeBorder(
                                LinearGradient(
                                    stops: [
                                        .init(color: colorScheme == .dark ? Color.white.opacity(0.32) : Color.white.opacity(0.70), location: 0.0),
                                        .init(color: colorScheme == .dark ? Color.white.opacity(0.12) : Color.white.opacity(0.25), location: 0.4),
                                        .init(color: colorScheme == .dark ? Color.black.opacity(0.22) : Color.black.opacity(0.05), location: 1.0)
                                    ],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                ),
                                lineWidth: 1
                            )
                    }
                    .shadow(
                        color: colorScheme == .dark
                            ? Color.black.opacity(0.45)
                            : Color.black.opacity(0.10),
                        radius: 14,
                        x: 0,
                        y: 6
                    )
                
                Image(systemName: "plus")
                    .font(.system(size: iconSize, weight: .semibold))
                    .foregroundStyle(colorScheme == .dark ? Color.white : Color.primary)
            }
            .frame(width: 58, height: 58)
        }
        .buttonStyle(GlassTapButtonStyle())
        .offset(y: isHidden ? 100 : 0)
        .opacity(isHidden ? 0 : 1)
        .allowsHitTesting(!isHidden)
        .accessibilityLabel(accessibilityLabelText)
        .accessibilityHint("Double tap to open creation sheet")
    }
}

// MARK: - Apple Floating Menu Bar

struct AppleFloatingMenuBar: View {
    @Binding var selectedTab: MainTab
    let onPlusTapped: () -> Void
    var isHidden: Bool = false
    
    @Environment(\.colorScheme) private var colorScheme
    @Namespace private var tabNamespace
    
    var body: some View {
        HStack(alignment: .center, spacing: 0) {
            // MARK: - Left Floating Capsule (2 Tabs)
            HStack(spacing: 4) {
                ForEach(MainTab.allCases) { tab in
                    tabButton(for: tab)
                }
            }
            .padding(5)
            .background {
                Capsule()
                    .fill(.ultraThinMaterial)
                    .overlay {
                        Capsule()
                            .fill(
                                LinearGradient(
                                    colors: colorScheme == .dark
                                        ? [Color.white.opacity(0.09), Color.white.opacity(0.02)]
                                        : [Color.white.opacity(0.50), Color.white.opacity(0.14)],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                    }
            }
            .clipShape(Capsule())
            .overlay {
                Capsule()
                    .strokeBorder(
                        LinearGradient(
                            stops: [
                                .init(color: colorScheme == .dark ? Color.white.opacity(0.32) : Color.white.opacity(0.70), location: 0.0),
                                .init(color: colorScheme == .dark ? Color.white.opacity(0.12) : Color.white.opacity(0.25), location: 0.4),
                                .init(color: colorScheme == .dark ? Color.black.opacity(0.22) : Color.black.opacity(0.05), location: 1.0)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ),
                        lineWidth: 1
                    )
            }
            .shadow(
                color: colorScheme == .dark
                    ? Color.black.opacity(0.45)
                    : Color.black.opacity(0.10),
                radius: 14,
                x: 0,
                y: 6
            )
            
            Spacer(minLength: 16)
            
            // MARK: - Right Floating Circular Button (+)
            FloatingAddButton(
                action: onPlusTapped,
                accessibilityLabelText: "Add new \(selectedTab.rawValue.lowercased())"
            )
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 8)
        .offset(y: isHidden ? 110 : 0)
        .opacity(isHidden ? 0 : 1)
        .allowsHitTesting(!isHidden)
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Main Navigation Bar")
        .accessibilityHint("Floating navigation bar")
        .sensoryFeedback(.selection, trigger: selectedTab)
    }
    
    // MARK: - Tab Button Component
    @ViewBuilder
    private func tabButton(for tab: MainTab) -> some View {
        let isSelected = selectedTab == tab
        
        Button {
            withAnimation(.spring(response: 0.32, dampingFraction: 0.78)) {
                selectedTab = tab
            }
        } label: {
            VStack(spacing: 3) {
                Image(systemName: tab.iconName)
                    .font(.body.weight(isSelected ? .bold : .medium))
                
                Text(tab.rawValue)
                    .font(.caption2.weight(isSelected ? .semibold : .medium))
            }
            .foregroundStyle(
                isSelected
                    ? Color.accentColor
                    : (colorScheme == .dark ? Color.white.opacity(0.85) : Color.primary.opacity(0.75))
            )
            .padding(.horizontal, 18)
            .padding(.vertical, 8)
            .frame(minWidth: 80, minHeight: 48)
            .background {
                if isSelected {
                    Capsule()
                        .fill(
                            colorScheme == .dark
                                ? Color.white.opacity(0.13)
                                : Color.white.opacity(0.85)
                        )
                        .overlay {
                            Capsule()
                                .strokeBorder(
                                    colorScheme == .dark
                                        ? Color.white.opacity(0.22)
                                        : Color.white.opacity(0.90),
                                    lineWidth: 0.8
                                )
                        }
                        .shadow(
                            color: colorScheme == .dark ? Color.black.opacity(0.28) : Color.black.opacity(0.06),
                            radius: 4,
                            x: 0,
                            y: 2
                        )
                        .matchedGeometryEffect(id: "ActiveTabIndicator", in: tabNamespace)
                }
            }
        }
        .buttonStyle(GlassTapButtonStyle())
        .accessibilityAddTraits(isSelected ? [.isSelected] : [])
        .accessibilityHint(isSelected ? "Currently selected tab" : "Double tap to switch to \(tab.rawValue)")
    }
}

#Preview {
    ZStack {
        Color.surfaceBackground.ignoresSafeArea()
        
        VStack {
            Spacer()
            AppleFloatingMenuBar(
                selectedTab: .constant(.transaction),
                onPlusTapped: {}
            )
        }
    }
}
