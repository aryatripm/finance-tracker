//
//  FinanceTrackerApp.swift
//  FinanceTracker
//
//  Created by Arya Majiah on 01/11/26.
//

import SwiftUI

@main
struct FinanceTrackerApp: App {
    @State private var appState = AppState()
    
    var body: some Scene {
        WindowGroup {
            Group {
                #if DEBUG
                if ProcessInfo.processInfo.arguments.contains("-ScreenTransactionsWithFilters") {
                    NavigationStack {
                        TransactionListView(viewModel: {
                            let vm = TransactionListViewModel()
                            vm.isShowingDateFilter = true
                            vm.applyDatePreset(.thisMonth)
                            return vm
                        }())
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenTransactions") {
                    NavigationStack {
                        TransactionListView()
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenAssets") {
                    NavigationStack {
                        AssetListView()
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenRecurring") {
                    NavigationStack {
                        RecurringTransactionsView(initialTab: 0)
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenRecurringCalendar") || ProcessInfo.processInfo.arguments.contains("-ScreenRecurringSubscriptions") {
                    NavigationStack {
                        RecurringTransactionsView(initialTab: 1)
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenCategories") {
                    NavigationStack {
                        CategoryListView()
                    }
                } else if ProcessInfo.processInfo.arguments.contains("-ScreenReport") {
                    NavigationStack {
                        ReportView()
                    }
                } else if appState.isAuthenticated {
                    MainTabView()
                } else {
                    LoginView()
                }
                #else
                if appState.isAuthenticated {
                    MainTabView()
                } else {
                    LoginView()
                }
                #endif
            }
            .environment(appState)
            .task {
                #if DEBUG
                if ProcessInfo.processInfo.arguments.contains("-ClearAuth") {
                    DependencyContainer.shared.keychain.clearAll()
                    appState.logout()
                }
                if ProcessInfo.processInfo.arguments.contains("-MockAuth") {
                    DependencyContainer.shared.keychain.save("mock-token", key: .accessToken)
                    appState.isAuthenticated = true
                }
                if ProcessInfo.processInfo.arguments.contains("-RunUnitTests") {
                    await ViewModelUnitTests.runAllTests()
                }
                #endif
                
                if appState.isAuthenticated {
                    await appState.fetchCurrentUser()
                }
            }
        }
    }
}
