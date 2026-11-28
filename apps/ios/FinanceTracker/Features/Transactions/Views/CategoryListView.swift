import SwiftUI

struct CategoryListView: View {
    @State private var viewModel = CategoryListViewModel()
    @State private var isButtonHidden = false
    
    var body: some View {
        ZStack(alignment: .bottomTrailing) {
            ScrollView {
                VStack(spacing: 16) {
                    // MARK: - Search Field
                    HStack(spacing: 8) {
                        Image(systemName: "magnifyingglass")
                            .foregroundStyle(.secondary)
                        
                        TextField("Search categories or subcategories...", text: $viewModel.searchText)
                            .textFieldStyle(.plain)
                        
                        if !viewModel.searchText.isEmpty {
                            Button {
                                viewModel.searchText = ""
                            } label: {
                                Image(systemName: "xmark.circle.fill")
                                    .foregroundStyle(.secondary)
                            }
                        }
                    }
                    .padding(12)
                    .liquidGlass(cornerRadius: 14)
                    .padding(.horizontal, 16)
                    
                    // MARK: - Category Content
                    if viewModel.isLoading && viewModel.categories.isEmpty {
                        VStack(spacing: 12) {
                            ProgressView()
                            Text("Loading categories...")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                        .padding(.vertical, 40)
                    } else if viewModel.groupedHierarchy.isEmpty && viewModel.standaloneCategories.isEmpty {
                        VStack(spacing: 8) {
                            Image(systemName: "square.grid.2x2")
                                .font(.largeTitle)
                                .foregroundStyle(.secondary)
                            Text("No Categories Found")
                                .font(.subheadline)
                                .fontWeight(.semibold)
                            Text(viewModel.searchText.isEmpty ? "Tap the '+' button below to add a category." : "Try a different search keyword.")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                    .frame(maxWidth: .infinity)
                    .padding(32)
                    .liquidGlass(cornerRadius: 20)
                    .padding(.horizontal, 16)
                } else {
                    // 1. Grouped Parent & Children Section
                    if !viewModel.groupedHierarchy.isEmpty {
                        VStack(alignment: .leading, spacing: 14) {
                            Text("Categories & Subcategories")
                                .font(.headline)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.primary)
                                .padding(.horizontal, 16)
                            
                            ForEach(viewModel.groupedHierarchy) { group in
                                parentCategoryCard(group: group)
                            }
                        }
                    }
                    
                    // 2. Standalone Categories Section
                    if !viewModel.standaloneCategories.isEmpty {
                        VStack(alignment: .leading, spacing: 12) {
                            Text("Other Categories")
                                .font(.headline)
                                .fontWeight(.semibold)
                                .foregroundStyle(Color.primary)
                                .padding(.horizontal, 16)
                            
                            VStack(spacing: 1) {
                                ForEach(viewModel.standaloneCategories) { cat in
                                    categoryRow(cat: cat, isChild: false)
                                    
                                    if cat.id != viewModel.standaloneCategories.last?.id {
                                        Divider()
                                            .padding(.leading, 68)
                                            .overlay(Color.borderDefault.opacity(0.3))
                                    }
                                }
                            }
                            .liquidGlass(cornerRadius: 20)
                            .padding(.horizontal, 16)
                        }
                    }
                }
            }
            .padding(.vertical, 16)
            .padding(.bottom, 80) // Clearance for floating action button
            .reportScrollMetrics(coordinateSpace: "CategoryScrollSpace")
        }
        .trackScrollVisibility(isHidden: $isButtonHidden, coordinateSpace: "CategoryScrollSpace")
        
        // MARK: - Floating Add Button (Bottom Right)
        FloatingAddButton(
            action: {
                viewModel.isShowingCreateSheet = true
            },
            accessibilityLabelText: "Create Category",
            isHidden: isButtonHidden
        )
        .padding(.trailing, 20)
        .padding(.bottom, 16)
    }
    .background {
        LiquidGlassBackdrop()
    }
    .navigationTitle("Categories")
    .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $viewModel.isShowingCreateSheet) {
            CategoryFormSheet(availableParents: viewModel.parentCategories) {
                await viewModel.refresh()
            }
        }
        .sheet(item: $viewModel.editingCategory) { cat in
            CategoryFormSheet(
                category: cat,
                availableParents: viewModel.parentCategories.filter { $0.id != cat.id }
            ) {
                await viewModel.refresh()
            }
        }
        .confirmationDialog(
            "Delete Category?",
            isPresented: $viewModel.isShowingDeleteConfirmation,
            titleVisibility: .visible
        ) {
            Button("Delete", role: .destructive) {
                Task { await viewModel.executeDelete() }
            }
            Button("Cancel", role: .cancel) {
                viewModel.categoryToDelete = nil
            }
        } message: {
            if let cat = viewModel.categoryToDelete {
                Text("Are you sure you want to delete '\(cat.name ?? "this category")'?")
            }
        }
        .refreshable {
            await viewModel.refresh()
        }
        .task {
            await viewModel.loadInitialData()
        }
    }
    
    // MARK: - Parent Category Card with Nested Children
    
    @ViewBuilder
    private func parentCategoryCard(group: CategoryHierarchyGroup) -> some View {
        VStack(spacing: 0) {
            // Parent Header Row
            Button {
                viewModel.editingCategory = group.parent
            } label: {
                HStack(spacing: 12) {
                    ZStack {
                        Circle()
                            .fill(Color.accentColor.opacity(0.14))
                            .frame(width: 44, height: 44)
                        Image(systemName: group.parent.icon ?? "folder.fill")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(Color.accentColor)
                    }
                    
                    VStack(alignment: .leading, spacing: 3) {
                        HStack(spacing: 6) {
                            Text(group.parent.name ?? "Parent Category")
                                .font(.body)
                                .fontWeight(.bold)
                                .foregroundStyle(Color.primary)
                            
                            Text("Parent")
                                .font(.caption2)
                                .fontWeight(.medium)
                                .padding(.horizontal, 6)
                                .padding(.vertical, 2)
                                .background(Capsule().fill(Color.accentColor.opacity(0.12)))
                                .foregroundStyle(Color.accentColor)
                        }
                        
                        if group.parent.hasBudget {
                            Text("Budget: \(CurrencyFormatter.formatIDR(group.parent.budgetDecimal))")
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                        } else {
                            Text("\(group.children.count) \(group.children.count == 1 ? "Subcategory" : "Subcategories")")
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                        }
                    }
                    
                    Spacer()
                    
                    Image(systemName: "chevron.right")
                        .font(.caption2)
                        .foregroundStyle(.tertiary)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .contextMenu {
                Button {
                    viewModel.editingCategory = group.parent
                } label: {
                    Label("Edit", systemImage: "pencil")
                }
                Button(role: .destructive) {
                    viewModel.confirmDelete(category: group.parent)
                } label: {
                    Label("Delete", systemImage: "trash")
                }
            }
            
            Divider()
                .overlay(Color.borderDefault.opacity(0.25))
            
            // Nested Children Rows
            VStack(spacing: 0) {
                ForEach(group.children) { child in
                    HStack(spacing: 12) {
                        // Tree branch connector
                        Image(systemName: "arrow.turn.down.right")
                            .font(.caption)
                            .foregroundStyle(.tertiary)
                            .padding(.leading, 8)
                        
                        ZStack {
                            Circle()
                                .fill(Color.foregroundTertiary.opacity(0.1))
                                .frame(width: 34, height: 34)
                            Image(systemName: child.icon ?? "tag.fill")
                                .font(.system(size: 14, weight: .medium))
                                .foregroundStyle(Color.primary)
                        }
                        
                        VStack(alignment: .leading, spacing: 2) {
                            Text(child.name ?? "Subcategory")
                                .font(.subheadline)
                                .fontWeight(.medium)
                                .foregroundStyle(Color.primary)
                            
                            if child.hasBudget {
                                HStack(spacing: 4) {
                                    Text(CurrencyFormatter.formatIDR(child.budgetDecimal))
                                    if child.usedBudgetDecimal > 0 {
                                        Text("• \(Int(child.budgetUsagePercentage))% used")
                                            .foregroundStyle(child.budgetUsageRatio > 1.0 ? Color.statusDestructive : Color.secondary)
                                    }
                                }
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                            }
                        }
                        
                        Spacer()
                        
                        Button {
                            viewModel.editingCategory = child
                        } label: {
                            Image(systemName: "pencil")
                                .font(.caption)
                                .foregroundStyle(.tertiary)
                        }
                        .buttonStyle(.plain)
                    }
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(Color.white.opacity(0.02))
                    .contentShape(Rectangle())
                    .onTapGesture {
                        viewModel.editingCategory = child
                    }
                    .contextMenu {
                        Button {
                            viewModel.editingCategory = child
                        } label: {
                            Label("Edit", systemImage: "pencil")
                        }
                        Button(role: .destructive) {
                            viewModel.confirmDelete(category: child)
                        } label: {
                            Label("Delete", systemImage: "trash")
                        }
                    }
                    
                    if child.id != group.children.last?.id {
                        Divider()
                            .padding(.leading, 70)
                            .overlay(Color.borderDefault.opacity(0.15))
                    }
                }
            }
            .padding(.leading, 8)
            .background(Color.black.opacity(0.02))
        }
        .liquidGlass(cornerRadius: 20)
        .padding(.horizontal, 16)
    }
    
    // MARK: - Single Category Row
    
    @ViewBuilder
    private func categoryRow(cat: TransactionCategoryResponse, isChild: Bool) -> some View {
        Button {
            viewModel.editingCategory = cat
        } label: {
            HStack(spacing: 14) {
                ZStack {
                    Circle()
                        .fill(Color.accentColor.opacity(0.12))
                        .frame(width: 42, height: 42)
                    
                    Image(systemName: cat.icon ?? "tag.fill")
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundStyle(Color.accentColor)
                }
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(cat.name ?? "Category")
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundStyle(Color.primary)
                    
                    if cat.hasBudget {
                        HStack(spacing: 6) {
                            Text("Budget: \(CurrencyFormatter.formatIDR(cat.budgetDecimal))")
                            if cat.usedBudgetDecimal > 0 {
                                Text("•")
                                Text("\(Int(cat.budgetUsagePercentage))% used")
                                    .foregroundStyle(cat.budgetUsageRatio > 1.0 ? Color.statusDestructive : Color.secondary)
                            }
                        }
                        .font(.caption2)
                        .foregroundStyle(.secondary)
                    } else {
                        Text("No budget set")
                            .font(.caption2)
                            .foregroundStyle(.tertiary)
                    }
                }
                
                Spacer()
                
                Image(systemName: "chevron.right")
                    .font(.caption2)
                    .foregroundStyle(.tertiary)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .contextMenu {
            Button {
                viewModel.editingCategory = cat
            } label: {
                Label("Edit", systemImage: "pencil")
            }
            
            Button(role: .destructive) {
                viewModel.confirmDelete(category: cat)
            } label: {
                Label("Delete", systemImage: "trash")
            }
        }
    }
}

#Preview {
    NavigationStack {
        CategoryListView()
    }
}
