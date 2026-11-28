import SwiftUI

struct AssetListView: View {
    private var isShowingCreateTrigger: Binding<Bool>?
    private var isMenuBarHiddenBinding: Binding<Bool>?
    @State private var viewModel: AssetListViewModel
    @State private var localIsMenuBarHidden = false
    
    private var effectiveIsMenuBarHidden: Binding<Bool> {
        isMenuBarHiddenBinding ?? $localIsMenuBarHidden
    }
    
    init(
        viewModel: AssetListViewModel = AssetListViewModel(),
        isShowingCreateTrigger: Binding<Bool>? = nil,
        isMenuBarHidden: Binding<Bool>? = nil
    ) {
        _viewModel = State(initialValue: viewModel)
        self.isShowingCreateTrigger = isShowingCreateTrigger
        self.isMenuBarHiddenBinding = isMenuBarHidden
    }
    
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 20) {
                    // MARK: - 1. Portfolio Summary Card (Liquid Glass)
                    summaryCardSection
                    
                    // MARK: - 2. Filter Chips (Horizontal Scroll)
                    filterChipsSection
                    
                    // MARK: - 3. Holdings List Section
                    holdingsListSection
                }
                .padding(.vertical, 16)
                .padding(.bottom, 90) // Menubar clearance
                .reportScrollMetrics(coordinateSpace: "AssetScrollSpace")
            }
            .trackScrollVisibility(isHidden: effectiveIsMenuBarHidden, coordinateSpace: "AssetScrollSpace")
            .background {
                LiquidGlassBackdrop()
            }
            .navigationTitle("Assets")
            .navigationBarTitleDisplayMode(.inline)
            .refreshable {
                await viewModel.refresh()
            }
            .sheet(isPresented: $viewModel.isShowingCreateSheet) {
                AssetFormSheet(asset: nil) {
                    Task { await viewModel.refresh() }
                }
            }
            .sheet(item: $viewModel.editingAsset) { asset in
                AssetFormSheet(asset: asset) {
                    Task { await viewModel.refresh() }
                }
            }
            .confirmationDialog(
                "Delete Asset?",
                isPresented: $viewModel.isShowingDeleteConfirmation,
                titleVisibility: .visible
            ) {
                Button("Delete", role: .destructive) {
                    Task { await viewModel.executeDelete() }
                }
                Button("Cancel", role: .cancel) {
                    viewModel.assetToDelete = nil
                }
            } message: {
                if let asset = viewModel.assetToDelete {
                    Text("Are you sure you want to remove '\(asset.name ?? "this asset")' from your portfolio?")
                }
            }
            .onChange(of: isShowingCreateTrigger?.wrappedValue) { _, newValue in
                if newValue == true {
                    viewModel.isShowingCreateSheet = true
                    isShowingCreateTrigger?.wrappedValue = false
                }
            }
            .task {
                await viewModel.loadInitialData()
            }
        }
    }
    
    // MARK: - Summary Card Section
    
    private var summaryCardSection: some View {
        let summary = viewModel.summary
        let totalVal = summary?.totalValue ?? 0
        let totalCost = summary?.totalCost ?? 0
        let profitLoss = summary?.totalProfitLoss ?? 0
        let profitLossPct = summary?.totalProfitLossPercentage ?? 0
        let isProfitable = profitLoss >= 0
        
        return VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("Total Portfolio Value")
                    .font(.caption)
                    .fontWeight(.medium)
                    .foregroundStyle(.secondary)
                    .textCase(.uppercase)
                
                Spacer()
                
                if totalVal > 0 || profitLoss != 0 {
                    HStack(spacing: 4) {
                        Image(systemName: isProfitable ? "arrow.trend.up" : "arrow.trend.down")
                            .font(.caption2)
                        Text("\(isProfitable ? "+" : "")\(String(format: "%.1f", NSDecimalNumber(decimal: profitLossPct).doubleValue))%")
                            .font(.caption)
                            .fontWeight(.bold)
                    }
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .foregroundStyle(isProfitable ? Color.statusSuccess : Color.statusDestructive)
                    .liquidGlassPill()
                }
            }
            
            Text(CurrencyFormatter.formatIDR(totalVal))
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .foregroundStyle(Color.primary)
                .contentTransition(.numericText())
            
            HStack(spacing: 16) {
                HStack(spacing: 4) {
                    Image(systemName: isProfitable ? "arrow.up.right" : "arrow.down.right")
                        .font(.caption2)
                    Text("\(CurrencyFormatter.formatSignedIDR(profitLoss)) return")
                        .font(.caption)
                        .fontWeight(.medium)
                }
                .foregroundStyle(isProfitable ? Color.statusSuccess : Color.statusDestructive)
                
                Spacer()
                
                Text("\(viewModel.assets.count) \(viewModel.assets.count == 1 ? "Asset" : "Assets")")
                    .font(.caption)
                    .fontWeight(.semibold)
                    .foregroundStyle(.secondary)
            }
            
            Divider()
                .overlay(Color.borderDefault.opacity(0.3))
            
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Total Cost")
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                    Text(CurrencyFormatter.formatIDR(totalCost))
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                }
                
                Spacer()
                
                VStack(alignment: .trailing, spacing: 2) {
                    Text("Current Value")
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                    Text(CurrencyFormatter.formatIDR(totalVal))
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                }
            }
            
            // Breakdown chips per asset type
            if let breakdown = summary?.breakdown, !breakdown.isEmpty {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(breakdown) { item in
                            if let type = item.type {
                                HStack(spacing: 5) {
                                    Image(systemName: type.iconName)
                                        .font(.caption2)
                                    Text(type.displayName)
                                        .font(.caption2)
                                        .fontWeight(.medium)
                                    if let count = item.count {
                                        Text("(\(count))")
                                            .font(.caption2)
                                            .foregroundStyle(.secondary)
                                    }
                                }
                                .padding(.horizontal, 10)
                                .padding(.vertical, 5)
                                .background(Color.foregroundTertiary.opacity(0.12))
                                .clipShape(Capsule())
                            }
                        }
                    }
                }
                .padding(.top, 2)
            }
        }
        .padding(18)
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    // MARK: - Filter Chips Section
    
    private var filterChipsSection: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                // All Chip
                filterChip(
                    title: "All",
                    icon: "square.grid.2x2",
                    isSelected: viewModel.selectedTypeFilter == nil
                ) {
                    viewModel.selectedTypeFilter = nil
                }
                
                // Asset Type Chips
                ForEach(AssetType.allCases) { type in
                    filterChip(
                        title: type.displayName,
                        icon: type.iconName,
                        isSelected: viewModel.selectedTypeFilter == type
                    ) {
                        if viewModel.selectedTypeFilter == type {
                            viewModel.selectedTypeFilter = nil
                        } else {
                            viewModel.selectedTypeFilter = type
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 2)
        }
    }
    
    @ViewBuilder
    private func filterChip(title: String, icon: String, isSelected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 5) {
                Image(systemName: icon)
                    .font(.caption2)
                Text(title)
                    .font(.caption)
                    .fontWeight(isSelected ? .semibold : .medium)
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .foregroundStyle(isSelected ? Color.primary : Color.secondary)
            .liquidGlassPill(hasBorder: true, hasShadow: false)
        }
        .buttonStyle(.plain)
    }
    
    // MARK: - Holdings List Section
    
    private var holdingsListSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                if let total = viewModel.totalItemsCount, total > viewModel.filteredAssets.count {
                    Text("Holdings (\(viewModel.filteredAssets.count) of \(total))")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                } else {
                    Text("Holdings (\(viewModel.filteredAssets.count))")
                        .font(.headline)
                        .fontWeight(.semibold)
                        .foregroundStyle(Color.primary)
                }
                
                if viewModel.isFilterLoading {
                    ProgressView()
                        .scaleEffect(0.7)
                }
                
                Spacer()
            }
            .padding(.horizontal, 16)
            
            if (viewModel.isLoading || viewModel.isFilterLoading) && viewModel.assets.isEmpty {
                VStack(spacing: 12) {
                    ProgressView()
                    Text(viewModel.isFilterLoading ? "Filtering asset holdings..." : "Loading asset holdings...")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 40)
            } else if let errorMessage = viewModel.errorMessage, viewModel.filteredAssets.isEmpty {
                VStack(spacing: 10) {
                    Image(systemName: "exclamationmark.triangle")
                        .font(.largeTitle)
                        .foregroundStyle(Color.statusDestructive)
                    Text("Failed to Load Assets")
                        .font(.subheadline)
                        .fontWeight(.semibold)
                    Text(errorMessage)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 16)
                    Button {
                        Task { await viewModel.refresh() }
                    } label: {
                        Label("Try Again", systemImage: "arrow.clockwise")
                            .font(.caption)
                            .fontWeight(.semibold)
                    }
                    .buttonStyle(.bordered)
                    .tint(Color.accentColor)
                    .padding(.top, 4)
                }
                .frame(maxWidth: .infinity)
                .padding(32)
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
            } else if viewModel.filteredAssets.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "chart.pie")
                        .font(.largeTitle)
                        .foregroundStyle(.secondary)
                    Text("No Assets Found")
                        .font(.subheadline)
                        .fontWeight(.semibold)
                    Text(viewModel.selectedTypeFilter != nil ? "No assets in this category." : "Tap '+' above to add your first asset.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(32)
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
            } else {
                VStack(spacing: 1) {
                    ForEach(viewModel.filteredAssets) { asset in
                        Button {
                            viewModel.editingAsset = asset
                        } label: {
                            HStack(spacing: 12) {
                                // Icon
                                ZStack {
                                    Circle()
                                        .fill(Color.accentColor.opacity(0.12))
                                        .frame(width: 42, height: 42)
                                    Image(systemName: asset.type?.iconName ?? "banknote")
                                        .font(.system(size: 16, weight: .semibold))
                                        .foregroundStyle(Color.accentColor)
                                }
                                
                                // Name, Ticker, Quantity
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(asset.name ?? "Unnamed Asset")
                                        .font(.subheadline)
                                        .fontWeight(.semibold)
                                        .foregroundStyle(Color.primary)
                                        .lineLimit(1)
                                    
                                    HStack(spacing: 6) {
                                        if let symbol = asset.symbol, !symbol.isEmpty {
                                            Text(symbol)
                                                .font(.caption2)
                                                .fontWeight(.bold)
                                                .foregroundStyle(Color.primary)
                                                .padding(.horizontal, 6)
                                                .padding(.vertical, 1)
                                                .background(Color.foregroundTertiary.opacity(0.15))
                                                .clipShape(RoundedRectangle(cornerRadius: 4))
                                        }
                                        
                                        if let qty = asset.quantity {
                                            Text("\(qty.description) unit")
                                                .font(.caption2)
                                                .foregroundStyle(.secondary)
                                        }
                                        
                                        if let type = asset.type {
                                            Text("•")
                                                .font(.caption2)
                                                .foregroundStyle(.tertiary)
                                            Text(type.displayName)
                                                .font(.caption2)
                                                .foregroundStyle(.secondary)
                                        }
                                    }
                                }
                                
                                Spacer()
                                
                                // Total Value & Profit/Loss
                                VStack(alignment: .trailing, spacing: 2) {
                                    Text(CurrencyFormatter.formatIDR(asset.totalValue ?? 0))
                                        .font(.subheadline)
                                        .fontWeight(.bold)
                                        .foregroundStyle(Color.primary)
                                    
                                    let pl = asset.profitLoss ?? 0
                                    let plPct = asset.profitLossPercentage ?? 0
                                    let isProf = (asset.profitLoss ?? 0) >= 0
                                    
                                    HStack(spacing: 2) {
                                        Image(systemName: isProf ? "arrow.up.right" : "arrow.down.right")
                                            .font(.system(size: 8, weight: .bold))
                                        Text("\(isProf ? "+" : "")\(String(format: "%.1f", NSDecimalNumber(decimal: plPct).doubleValue))%")
                                            .font(.caption2)
                                            .fontWeight(.semibold)
                                    }
                                    .foregroundStyle(isProf ? Color.statusSuccess : Color.statusDestructive)
                                }
                            }
                            .padding(.horizontal, 16)
                            .padding(.vertical, 12)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        .onAppear {
                            Task {
                                await viewModel.loadNextPageIfNeeded(currentItem: asset)
                            }
                        }
                        .contextMenu {
                            Button {
                                viewModel.editingAsset = asset
                            } label: {
                                Label("Edit", systemImage: "pencil")
                            }
                            Button(role: .destructive) {
                                viewModel.confirmDelete(asset: asset)
                            } label: {
                                Label("Delete", systemImage: "trash")
                            }
                        }
                        
                        if asset.id != viewModel.filteredAssets.last?.id {
                            Divider()
                                .padding(.leading, 70)
                                .overlay(Color.borderDefault.opacity(0.3))
                        }
                    }
                }
                .liquidGlass(cornerRadius: 20)
                .padding(.horizontal, 16)
                
                if viewModel.isLoadingNextPage {
                    ProgressView()
                        .padding(.vertical, 16)
                        .frame(maxWidth: .infinity)
                }
            }
        }
    }
}

#Preview {
    AssetListView()
}
