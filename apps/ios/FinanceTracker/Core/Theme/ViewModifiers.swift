import SwiftUI

// MARK: - Liquid Glass Modifier (Apple Human Interface Guidelines Compliant)

struct LiquidGlassModifier: ViewModifier {
    var cornerRadius: CGFloat = 16
    var material: Material = .ultraThinMaterial
    var hasShadow: Bool = true
    
    @Environment(\.colorScheme) private var colorScheme
    
    func body(content: Content) -> some View {
        content
            .background {
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .fill(material)
                    .overlay {
                        // Subtle specular sheen / directional gradient reflection
                        RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                            .fill(
                                LinearGradient(
                                    colors: colorScheme == .dark
                                        ? [Color.white.opacity(0.08), Color.white.opacity(0.01)]
                                        : [Color.white.opacity(0.50), Color.white.opacity(0.12)],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                    }
            }
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay {
                // Precision glass rim / specular edge stroke
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .strokeBorder(
                        LinearGradient(
                            stops: [
                                .init(color: colorScheme == .dark ? Color.white.opacity(0.28) : Color.white.opacity(0.65), location: 0.0),
                                .init(color: colorScheme == .dark ? Color.white.opacity(0.10) : Color.white.opacity(0.25), location: 0.4),
                                .init(color: colorScheme == .dark ? Color.black.opacity(0.25) : Color.black.opacity(0.04), location: 1.0)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ),
                        lineWidth: 1
                    )
            }
            .shadow(
                color: colorScheme == .dark
                    ? Color.black.opacity(0.35)
                    : Color.black.opacity(0.05),
                radius: hasShadow ? 12 : 0,
                x: 0,
                y: hasShadow ? 6 : 0
            )
            .shadow(
                color: colorScheme == .dark
                    ? Color.black.opacity(0.20)
                    : Color.black.opacity(0.02),
                radius: hasShadow ? 3 : 0,
                x: 0,
                y: hasShadow ? 1 : 0
            )
    }
}

// MARK: - Liquid Glass Pill Modifier

struct LiquidGlassPillModifier: ViewModifier {
    var hasBorder: Bool = true
    var hasShadow: Bool = true
    @Environment(\.colorScheme) private var colorScheme
    
    func body(content: Content) -> some View {
        content
            .background {
                Capsule()
                    .fill(.ultraThinMaterial)
                    .overlay {
                        Capsule()
                            .fill(
                                LinearGradient(
                                    colors: colorScheme == .dark
                                        ? [Color.white.opacity(0.12), Color.white.opacity(0.02)]
                                        : [Color.white.opacity(0.55), Color.white.opacity(0.18)],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                    }
            }
            .clipShape(Capsule())
            .overlay {
                if hasBorder {
                    Capsule()
                        .strokeBorder(
                            LinearGradient(
                                colors: colorScheme == .dark
                                    ? [Color.white.opacity(0.30), Color.white.opacity(0.08)]
                                    : [Color.white.opacity(0.70), Color.white.opacity(0.25)],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            ),
                            lineWidth: 1
                        )
                }
            }
            .shadow(
                color: colorScheme == .dark ? Color.black.opacity(0.25) : Color.black.opacity(0.04),
                radius: hasShadow ? 4 : 0,
                x: 0,
                y: hasShadow ? 2 : 0
            )
    }
}

// MARK: - Liquid Glass Backdrop (Ambient Refraction Engine)

struct LiquidGlassBackdrop: View {
    @Environment(\.colorScheme) private var colorScheme
    
    var body: some View {
        ZStack {
            Color.surfaceBackground
                .ignoresSafeArea()
            
            // Ambient luminous orbs / fluid gradients for authentic glass refraction
            GeometryReader { proxy in
                let w = proxy.size.width
                let h = proxy.size.height
                
                ZStack {
                    // Top-leading subtle ambient aura
                    Circle()
                        .fill(
                            RadialGradient(
                                colors: colorScheme == .dark
                                    ? [Color.blue.opacity(0.14), Color.purple.opacity(0.05), Color.clear]
                                    : [Color.blue.opacity(0.09), Color.indigo.opacity(0.04), Color.clear],
                                center: .center,
                                startRadius: 10,
                                endRadius: w * 0.7
                            )
                        )
                        .frame(width: w * 1.3, height: w * 1.3)
                        .position(x: w * 0.15, y: h * 0.12)
                        .blur(radius: 55)
                    
                    // Mid-trailing soft cyan / emerald aura
                    Circle()
                        .fill(
                            RadialGradient(
                                colors: colorScheme == .dark
                                    ? [Color.teal.opacity(0.10), Color.clear]
                                    : [Color.teal.opacity(0.07), Color.clear],
                                center: .center,
                                startRadius: 10,
                                endRadius: w * 0.65
                            )
                        )
                        .frame(width: w * 1.1, height: w * 1.1)
                        .position(x: w * 0.9, y: h * 0.45)
                        .blur(radius: 65)
                    
                    // Lower ambient warm / violet aura
                    Circle()
                        .fill(
                            RadialGradient(
                                colors: colorScheme == .dark
                                    ? [Color.indigo.opacity(0.08), Color.clear]
                                    : [Color.indigo.opacity(0.05), Color.clear],
                                center: .center,
                                startRadius: 10,
                                endRadius: w * 0.6
                            )
                        )
                        .frame(width: w, height: w)
                        .position(x: w * 0.3, y: h * 0.8)
                        .blur(radius: 70)
                }
            }
            .ignoresSafeArea()
        }
    }
}

// MARK: - Legacy & Universal View Extensions

extension View {
    /// Applies modern Apple-grade Liquid Glass material styling
    func liquidGlass(cornerRadius: CGFloat = 16, material: Material = .ultraThinMaterial, hasShadow: Bool = true) -> some View {
        modifier(LiquidGlassModifier(cornerRadius: cornerRadius, material: material, hasShadow: hasShadow))
    }
    
    /// Applies liquid glass styling to capsules, pills, badges, and chips
    func liquidGlassPill(hasBorder: Bool = true, hasShadow: Bool = true) -> some View {
        modifier(LiquidGlassPillModifier(hasBorder: hasBorder, hasShadow: hasShadow))
    }
    
    func cardStyle() -> some View {
        liquidGlass(cornerRadius: 16)
    }
}

// MARK: - Status Badge (Liquid Glass Enhanced)

struct StatusBadge: View {
    let text: String
    let isPositive: Bool
    
    var body: some View {
        Text(text)
            .font(.caption2)
            .fontWeight(.semibold)
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .foregroundStyle(isPositive ? Color.statusSuccess : Color.statusDestructive)
            .background(
                (isPositive ? Color.statusSuccess : Color.statusDestructive)
                    .opacity(0.12)
            )
            .liquidGlassPill(hasBorder: true, hasShadow: false)
    }
}
