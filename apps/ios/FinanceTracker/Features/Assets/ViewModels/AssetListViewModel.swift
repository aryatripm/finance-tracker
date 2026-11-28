import Foundation
import SwiftUI

@Observable
final class AssetListViewModel {
    var summary: AssetSummaryResponse?
    var assets: [AssetResponse] = []
    
    var totalItemsCount: Int? = nil
    var isFilterLoading = false
    private var filterTask: Task<Void, Never>?
    
    var selectedTypeFilter: AssetType? = nil {
        didSet {
            guard selectedTypeFilter != oldValue else { return }
            triggerFilterReload(debounce: false)
        }
    }
    var searchText: String = "" {
        didSet {
            guard searchText != oldValue else { return }
            triggerFilterReload(debounce: true)
        }
    }
    
    var isLoading = false
    var isRefreshing = false
    var isLoadingNextPage = false
    var errorMessage: String?
    
    var currentPage = 0
    var hasMorePages = true
    
    var editingAsset: AssetResponse?
    var isShowingCreateSheet = false
    var assetToDelete: AssetResponse?
    var isShowingDeleteConfirmation = false
    
    private let assetService: any AssetServiceProtocol
    
    init(assetService: any AssetServiceProtocol = DependencyContainer.shared.assetService) {
        self.assetService = assetService
    }
    
    // MARK: - Server-Side Filter Construction
    
    var serverFilterString: String {
        var parts: [String] = []
        
        if let type = selectedTypeFilter {
            parts.append("type eq \(type.rawValue)")
        }
        
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        if !trimmed.isEmpty {
            let sanitized = trimmed.replacingOccurrences(of: "\"", with: "")
            parts.append("name lk \"\(sanitized)\"")
        }
        
        return parts.joined(separator: " and ")
    }
    
    func triggerFilterReload(debounce: Bool = false) {
        filterTask?.cancel()
        filterTask = Task { @MainActor [weak self] in
            if debounce {
                try? await Task.sleep(nanoseconds: 350_000_000)
            } else {
                await Task.yield()
            }
            guard !Task.isCancelled else { return }
            await self?.fetchAssets(page: 0, reset: true)
        }
    }
    
    func applyFilters() async {
        filterTask?.cancel()
        await fetchAssets(page: 0, reset: true)
    }
    
    // MARK: - Filtered Assets (In-memory fallback & instant preview)
    
    var filteredAssets: [AssetResponse] {
        var result = assets
        
        if let type = selectedTypeFilter {
            result = result.filter { $0.type == type }
        }
        
        let trimmedSearch = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if !trimmedSearch.isEmpty {
            result = result.filter { asset in
                let nameMatch = asset.name?.lowercased().contains(trimmedSearch) == true
                let symbolMatch = asset.symbol?.lowercased().contains(trimmedSearch) == true
                return nameMatch || symbolMatch
            }
        }
        
        return result
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        guard !isLoading else { return }
        isLoading = true
        errorMessage = nil
        
        async let summaryTask = fetchSummary()
        async let listTask = fetchAssets(page: 0, reset: true)
        
        _ = await (summaryTask, listTask)
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        async let summaryTask = fetchSummary()
        async let listTask = fetchAssets(page: 0, reset: true)
        
        _ = await (summaryTask, listTask)
        
        isRefreshing = false
    }
    
    func loadNextPageIfNeeded(currentItem: AssetResponse) async {
        guard hasMorePages, !isLoadingNextPage, !isLoading, !isFilterLoading else { return }
        guard let last = filteredAssets.last, last.id == currentItem.id else { return }
        
        isLoadingNextPage = true
        await fetchAssets(page: currentPage + 1, reset: false)
        isLoadingNextPage = false
    }
    
    // MARK: - Private API Calls
    
    private func fetchSummary() async {
        do {
            summary = try await assetService.getSummary()
        } catch {
            // Teleransi jika backend summary belum ada data
        }
    }
    
    private func fetchAssets(page: Int, reset: Bool) async {
        do {
            if reset {
                isFilterLoading = true
            }
            let filter = serverFilterString
            let response = try await assetService.listAssets(
                page: page,
                size: 20,
                filter: filter,
                sort: "id desc"
            )
            let newItems = response.data ?? []
            
            if reset {
                assets = newItems
            } else {
                assets.append(contentsOf: newItems)
            }
            
            currentPage = page
            totalItemsCount = response.paging?.totalItem
            if let paging = response.paging, let totalPage = paging.totalPage {
                hasMorePages = (page + 1) < totalPage
            } else {
                hasMorePages = !newItems.isEmpty
            }
            isFilterLoading = false
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
            isFilterLoading = false
        } catch {
            errorMessage = error.localizedDescription
            isFilterLoading = false
        }
    }
    
    // MARK: - Delete Action
    
    func confirmDelete(asset: AssetResponse) {
        assetToDelete = asset
        isShowingDeleteConfirmation = true
    }
    
    func executeDelete() async {
        guard let item = assetToDelete else { return }
        
        do {
            try await assetService.deleteAsset(id: item.id)
            assets.removeAll { $0.id == item.id }
            if let count = totalItemsCount {
                totalItemsCount = max(0, count - 1)
            }
            assetToDelete = nil
            // Refresh ringkasan di background
            await fetchSummary()
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
