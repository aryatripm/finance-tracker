import Foundation
import SwiftUI

struct CategoryHierarchyGroup: Identifiable {
    let parent: TransactionCategoryResponse
    let children: [TransactionCategoryResponse]
    var id: Int { parent.id }
}

@Observable
final class CategoryListViewModel {
    var categories: [TransactionCategoryResponse] = []
    var searchText: String = ""
    
    var isLoading = false
    var isRefreshing = false
    var errorMessage: String?
    
    var isShowingCreateSheet = false
    var editingCategory: TransactionCategoryResponse?
    var categoryToDelete: TransactionCategoryResponse?
    var isShowingDeleteConfirmation = false
    
    private let transactionService: any TransactionCategoryServiceProtocol
    
    init(transactionService: any TransactionCategoryServiceProtocol = DependencyContainer.shared.transactionService) {
        self.transactionService = transactionService
    }
    
    // MARK: - Parent Categories (Root categories without parent)
    
    var parentCategories: [TransactionCategoryResponse] {
        categories.filter { $0.parent == nil }
    }
    
    // MARK: - Filtered Categories
    
    var filteredCategories: [TransactionCategoryResponse] {
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if trimmed.isEmpty {
            return categories
        }
        return categories.filter { cat in
            cat.name?.lowercased().contains(trimmed) == true
        }
    }
    
    // MARK: - Grouped Hierarchy (Parent with its Children)
    
    var groupedHierarchy: [CategoryHierarchyGroup] {
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let roots = categories.filter { $0.parent == nil }
        
        var groups: [CategoryHierarchyGroup] = []
        
        for root in roots {
            // Temukan semua child baik dari root.children maupun yang parent.id == root.id
            var childrenMap: [Int: TransactionCategoryResponse] = [:]
            
            if let embedded = root.children {
                for c in embedded {
                    childrenMap[c.id] = c
                }
            }
            for c in categories where c.parent?.id == root.id {
                childrenMap[c.id] = c
            }
            
            let allChildren = Array(childrenMap.values).sorted { ($0.name ?? "") < ($1.name ?? "") }
            
            // Hanya buat group beranak jika memiliki child
            guard !allChildren.isEmpty else { continue }
            
            if trimmed.isEmpty {
                groups.append(CategoryHierarchyGroup(parent: root, children: allChildren))
            } else {
                let rootMatches = root.name?.lowercased().contains(trimmed) == true
                let matchingChildren = allChildren.filter { $0.name?.lowercased().contains(trimmed) == true }
                
                if rootMatches {
                    groups.append(CategoryHierarchyGroup(parent: root, children: allChildren))
                } else if !matchingChildren.isEmpty {
                    groups.append(CategoryHierarchyGroup(parent: root, children: matchingChildren))
                }
            }
        }
        
        return groups.sorted { ($0.parent.name ?? "") < ($1.parent.name ?? "") }
    }
    
    // MARK: - Standalone Categories (Tanpa Parent & Tanpa Child)
    
    var standaloneCategories: [TransactionCategoryResponse] {
        let trimmed = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let groupedParentIds = Set(groupedHierarchy.map(\.parent.id))
        let childIds = Set(categories.compactMap { $0.parent?.id != nil ? $0.id : nil })
        
        let standalone = categories.filter { cat in
            cat.parent == nil && !groupedParentIds.contains(cat.id) && !childIds.contains(cat.id)
        }
        
        if trimmed.isEmpty {
            return standalone.sorted { ($0.name ?? "") < ($1.name ?? "") }
        }
        return standalone.filter { cat in
            cat.name?.lowercased().contains(trimmed) == true
        }.sorted { ($0.name ?? "") < ($1.name ?? "") }
    }
    
    // MARK: - Data Fetching
    
    func loadInitialData() async {
        guard !isLoading else { return }
        isLoading = true
        errorMessage = nil
        
        await fetchCategories()
        
        isLoading = false
    }
    
    func refresh() async {
        isRefreshing = true
        errorMessage = nil
        
        await fetchCategories()
        
        isRefreshing = false
    }
    
    private func fetchCategories() async {
        do {
            let response = try await transactionService.listCategories(page: 0, size: 100, filter: "", sort: "name asc")
            var allCats = response.data ?? []
            if let paging = response.paging, let totalPage = paging.totalPage, totalPage > 1 {
                for p in 1..<totalPage {
                    if let nextResp = try? await transactionService.listCategories(page: p, size: 100, filter: "", sort: "name asc"),
                       let more = nextResp.data {
                        allCats.append(contentsOf: more)
                    }
                }
            }
            categories = allCats
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
    
    // MARK: - Actions
    
    func confirmDelete(category: TransactionCategoryResponse) {
        categoryToDelete = category
        isShowingDeleteConfirmation = true
    }
    
    func executeDelete() async {
        guard let item = categoryToDelete else { return }
        do {
            try await transactionService.deleteCategory(id: item.id)
            categories.removeAll { $0.id == item.id }
            categoryToDelete = nil
        } catch let error as NetworkError {
            errorMessage = error.errorDescription
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
