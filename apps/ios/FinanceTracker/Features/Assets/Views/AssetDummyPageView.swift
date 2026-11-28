import SwiftUI

struct AssetDummyPageView: View {
    private var isShowingCreateTrigger: Binding<Bool>?
    @State private var isShowingCreateSheet = false
    @State private var selectedFilter: String = "All"
    
    init(isShowingCreateTrigger: Binding<Bool>? = nil) {
        self.isShowingCreateTrigger = isShowingCreateTrigger
    }
    
    private let dummyAssets: [DummyAssetItem] = [
        DummyAssetItem(
            id: 1,
            name: "Bank Central Asia (BCA)",
            symbol: "Checking",
            category: "Cash & Bank",
            value: 55000000,
            gainLossPercentage: 0.0,
            icon: "building.columns.fill",
            iconColor: Color.blue
        ),
        DummyAssetItem(
            id: 2,
            name: "Bank Central Asia Tbk",
            symbol: "BBCA.JK",
            category: "Stocks",
            value: 45000000,
            gainLossPercentage: 12.5,
            icon: "chart.line.uptrend.xyaxis",
            iconColor: Color.statusSuccess
        ),
        DummyAssetItem(
            id: 3,
            name: "Bitcoin",
            symbol: "BTC",
            category: "Crypto",
            value: 15450000,
            gainLossPercentage: 4.8,
            icon: "bitcoinsign.circle.fill",
            iconColor: Color.orange
        ),
        DummyAssetItem(
            id: 4,
            name: "Logam Mulia Antam",
            symbol: "GOLD",
            category: "Commodities",
            value: 10000000,
            gainLossPercentage: 2.1,
            icon: "sparkles",
            iconColor: Color.yellow
        )
    ]
    
    private var filteredAssets: [DummyAssetItem] {
        if selectedFilter == "All" {
            return dummyAssets
        }
        return dummyAssets.filter { $0.category.contains(selectedFilter) }
    }
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 20) {
                    // MARK: - Portfolio Summary Card (Liquid Glass)
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            Text("Total Portfolio Value")
                                .font(.subheadline)
                                .fontWeight(.medium)
                                .foregroundStyle(.secondary)
                            
                            Spacer()
                            
                            HStack(spacing: 4) {
                                Image(systemName: "arrow.trend.up")
                                    .font(.caption2)
                                Text("+8.4%")
                                    .font(.caption)
                                    .fontWeight(.bold)
                            }
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .foregroundStyle(Color.statusSuccess)
                            .liquidGlassPill()
                        }
                        
                        Text(CurrencyFormatter.formatIDR(125450000))
                            .font(.system(size: 32, weight: .bold, design: .rounded))
                            .foregroundStyle(Color.primary)
                        
                        HStack(spacing: 16) {
                            HStack(spacing: 4) {
                                Image(systemName: "arrow.up.right")
                                    .font(.caption2)
                                Text("+Rp9.750.000 return")
                                    .font(.caption)
                                    .fontWeight(.medium)
                            }
                            .foregroundStyle(Color.statusSuccess)
                            
                            Spacer()
                            
                            Text("4 Assets")
                                .font(.caption)
                                .fontWeight(.semibold)
                                .foregroundStyle(.secondary)
                        }
                    }
                    .padding(18)
                    .liquidGlass(cornerRadius: 20)
                    .padding(.horizontal, 16)
                    
                    // MARK: - Filter Chips (Liquid Glass)
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            filterChip(title: "All")
                            filterChip(title: "Cash & Bank")
                            filterChip(title: "Stocks")
                            filterChip(title: "Crypto")
                            filterChip(title: "Commodities")
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 2)
                    }
                    
                    // MARK: - Asset Holdings List (Liquid Glass)
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("Holdings (\(filteredAssets.count))")
                                .font(.headline)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.primary)
                            
                            Spacer()
                        }
                        .padding(.horizontal, 16)
                        
                        VStack(spacing: 1) {
                            ForEach(filteredAssets) { item in
                                HStack(spacing: 12) {
                                    ZStack {
                                        Circle()
                                            .fill(item.iconColor.opacity(0.14))
                                            .frame(width: 42, height: 42)
                                        
                                        Image(systemName: item.icon)
                                            .font(.system(size: 16, weight: .semibold))
                                            .foregroundStyle(item.iconColor)
                                    }
                                    
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text(item.name)
                                            .font(.subheadline)
                                            .fontWeight(.semibold)
                                            .foregroundStyle(Color.primary)
                                            .lineLimit(1)
                                        
                                        HStack(spacing: 6) {
                                            Text(item.symbol)
                                                .font(.caption2)
                                                .fontWeight(.medium)
                                                .foregroundStyle(.secondary)
                                            
                                            Text("•")
                                                .font(.caption2)
                                                .foregroundStyle(.tertiary)
                                            
                                            Text(item.category)
                                                .font(.caption2)
                                                .foregroundStyle(.secondary)
                                        }
                                    }
                                    
                                    Spacer()
                                    
                                    VStack(alignment: .trailing, spacing: 2) {
                                        Text(CurrencyFormatter.formatIDR(item.value))
                                            .font(.subheadline)
                                            .fontWeight(.bold)
                                            .foregroundStyle(Color.primary)
                                        
                                        if item.gainLossPercentage > 0 {
                                            Text("+\(String(format: "%.1f", item.gainLossPercentage))%")
                                                .font(.caption2)
                                                .fontWeight(.semibold)
                                                .foregroundStyle(Color.statusSuccess)
                                        } else {
                                            Text("0.0%")
                                                .font(.caption2)
                                                .foregroundStyle(.secondary)
                                        }
                                    }
                                }
                                .padding(.horizontal, 16)
                                .padding(.vertical, 12)
                                
                                if item.id != filteredAssets.last?.id {
                                    Divider()
                                        .padding(.leading, 70)
                                        .overlay(Color.borderDefault.opacity(0.3))
                                }
                            }
                        }
                        .liquidGlass(cornerRadius: 20)
                        .padding(.horizontal, 16)
                    }
                }
                .padding(.vertical, 16)
                .padding(.bottom, 80) // Clearance for floating menubar
            }
            .background {
                LiquidGlassBackdrop()
            }
            .navigationTitle("Assets")
            .navigationBarTitleDisplayMode(.inline)
            .sheet(isPresented: $isShowingCreateSheet) {
                AssetFormSheet(asset: nil) {
                    isShowingCreateSheet = false
                }
            }
            .onChange(of: isShowingCreateTrigger?.wrappedValue) { _, newValue in
                if newValue == true {
                    isShowingCreateSheet = true
                    isShowingCreateTrigger?.wrappedValue = false
                }
            }
        }
    }
    
    // MARK: - Filter Chip
    @ViewBuilder
    private func filterChip(title: String) -> some View {
        let isSelected = selectedFilter == title
        Button {
            selectedFilter = title
        } label: {
            Text(title)
                .font(.caption)
                .fontWeight(isSelected ? .semibold : .medium)
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .foregroundStyle(isSelected ? Color.primary : Color.secondary)
                .liquidGlassPill(hasBorder: true, hasShadow: false)
        }
        .buttonStyle(.plain)
    }
}

private struct DummyAssetItem: Identifiable {
    let id: Int
    let name: String
    let symbol: String
    let category: String
    let value: Decimal
    let gainLossPercentage: Double
    let icon: String
    let iconColor: Color
}

#Preview {
    AssetDummyPageView()
}
