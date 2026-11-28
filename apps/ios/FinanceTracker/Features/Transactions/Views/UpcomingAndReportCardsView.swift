import SwiftUI

struct UpcomingAndReportCardsView: View {
    var upcomingCount: Int = 3
    var upcomingAmount: Decimal = 10000
    
    var body: some View {
        HStack(spacing: 12) {
            // MARK: - Upcoming Recurring Card
            NavigationLink(value: HomeNavigationRoute.recurring) {
                QuickAccessCard(
                    icon: "calendar.badge.clock",
                    tint: .blue,
                    title: "Recurring",
                    value: "\(upcomingCount)",
                    subtitle: CurrencyFormatter.formatIDR(upcomingAmount)
                )
            }
            .buttonStyle(CardPressStyle())
            
            // MARK: - Monthly Report Card
            NavigationLink(value: HomeNavigationRoute.report) {
                QuickAccessCard(
                    icon: "chart.pie.fill",
                    tint: .purple,
                    title: "Report",
                    value: nil,
                    subtitle: "Monthly"
                )
            }
            .buttonStyle(CardPressStyle())
        }
    }
}

// MARK: - Quick Access Card

private struct QuickAccessCard: View {
    let icon: String
    let tint: Color
    let title: String
    let value: String?
    let subtitle: String
    
    @Environment(\.colorScheme) private var colorScheme
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            // Top row: icon + chevron
            HStack(alignment: .top) {
                // SF Symbol icon in tinted rounded square
                Image(systemName: icon)
                    .font(.system(size: 25, weight: .semibold))
                    .foregroundStyle(tint)
                    .frame(width: 50, height: 50)
                    .background(
                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                            .fill(tint.opacity(colorScheme == .dark ? 0.18 : 0.12))
                    )
                
                Spacer()
                
                Image(systemName: "chevron.right")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(.tertiary)
                    .padding(.top, 4)
            }
            
            Spacer(minLength: 2)
            
            // Bottom: title, optional value, subtitle
            VStack(alignment: .trailing, spacing: 2) {
                if let value {
                    Text(value)
                        .font(.system(size: 24, weight: .bold, design: .rounded))
                        .foregroundStyle(Color.primary)
                        .contentTransition(.numericText())
                }
                
                Text(title)
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(Color.primary)
                
                Text(subtitle)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
            }
            .frame(maxWidth: .infinity, alignment: .trailing)
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .frame(height: 140)
        .liquidGlass(cornerRadius: 18)
    }
}

// MARK: - Card Press Button Style

private struct CardPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1.0)
            .opacity(configuration.isPressed ? 0.85 : 1.0)
            .animation(.spring(response: 0.3, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

// MARK: - Preview

#Preview {
    NavigationStack {
        ZStack {
            LiquidGlassBackdrop()
            
            VStack {
                UpcomingAndReportCardsView()
                    .padding()
            }
        }
    }
}
