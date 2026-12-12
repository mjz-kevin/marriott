//
//  PaginatedList.swift
//  MarriottTrips
//
//  Created by Paul Kim on 7/1/25.
//

import SwiftUI
import CommonUI

struct PaginatedList<Item: Identifiable, ItemContent: View, Header: View, Footer: View, Loading: View, Empty: View>: View {
    let items: [Item]
    let hasMore: Bool
    let onTrigger: () async throws -> Void
    @ViewBuilder let itemContent: (Item) -> ItemContent
    @ViewBuilder let header: () -> Header
    @ViewBuilder let footer: () -> Footer
    @ViewBuilder let loadingView: () -> Loading
    @ViewBuilder let emptyView: () -> Empty

    @State private var paginationState: PaginationState = .idle
    @State private var triggeredItemIds: [Item.ID]?

    private enum PaginationState: String, Equatable {
        case idle
        case loading
        case failed
    }

    private var paginationTriggerId: Item.ID? {
        items.last?.id
    }

    private var paginationTriggerIds: [Item.ID] {
        items.map(\.id)
    }

    private var paginationRowId: String {
        "\(paginationTriggerIds)-\(paginationState.rawValue)"
    }

    init(
        items: [Item],
        hasMore: Bool,
        onTrigger: @escaping () async throws -> Void,
        @ViewBuilder itemContent: @escaping (Item) -> ItemContent,
        @ViewBuilder header: @escaping () -> Header,
        @ViewBuilder footer: @escaping () -> Footer,
        @ViewBuilder loadingView: @escaping () -> Loading,
        @ViewBuilder emptyView: @escaping () -> Empty
    ) {
        self.items = items
        self.hasMore = hasMore
        self.onTrigger = onTrigger
        self.itemContent = itemContent
        self.header = header
        self.footer = footer
        self.loadingView = loadingView
        self.emptyView = emptyView
    }
    
    var body: some View {
        List {
            // Header
            Section {
                header()
                    .listRowInsets(EdgeInsets())
                    .listRowSeparator(.hidden)
                    .listRowBackground(Color.clear)
            }
            
            Section {
                itemsView

                if !items.isEmpty && (hasMore || paginationState == .loading) {
                    paginationTrigger
                        .id(paginationRowId)
                }
            }
            
            // Footer
            footer()
                .listRowInsets(EdgeInsets())
                .listRowSeparator(.hidden)
                .listRowBackground(Color.clear)
        }
        .listStyle(.plain)
        .onChange(of: paginationTriggerIds) { previousIds, currentIds in
            guard currentIds.count <= previousIds.count else { return }
            triggeredItemIds = nil
            paginationState = .idle
        }
        //            .listRowSpacing(.space.demiXLarge)
        //            .contentMargins(.top, .space.demiXLarge, for: .scrollContent)
        //            .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
        //            .contentMargins(.bottom, .space.xLarge, for: .scrollContent)
        
    }
    
    @ViewBuilder var itemsView: some View {
        if items.isEmpty && paginationState != .loading {
            // Empty state
            emptyView()
                .listRowInsets(EdgeInsets())
                .listRowSeparator(.hidden)
                .listRowBackground(Color.clear)
        } else {
            // Items
            ForEach(items) { item in
                itemContent(item)
                    .listRowInsets(EdgeInsets())
                    .listRowSeparator(.hidden)
                    .listRowBackground(Color.clear)
                    .id(item.id)
            }
        }
    }

    @ViewBuilder var paginationTrigger: some View {
        Group {
            switch paginationState {
            case .idle:
                Color.clear
                    .frame(height: 1)
            case .loading:
                paginationRetryRow(isLoading: true)
            case .failed:
                paginationRetryRow(isLoading: false)
            }
        }
        .listRowInsets(EdgeInsets())
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
        .onAppear {
            loadMore()
        }
    }

    private func paginationRetryRow(isLoading: Bool) -> some View {
        Group {
            if isLoading {
                loadingView()
            } else {
                PaginatedListRetryView {
                    loadMore(allowRetry: true)
                }
            }
        }
    }

    @MainActor
    private func loadMore(allowRetry: Bool = false) {
        guard paginationTriggerId != nil else { return }
        let currentTriggerIds = paginationTriggerIds
        if !allowRetry {
            guard triggeredItemIds != currentTriggerIds else { return }
        }

        let canLoad = paginationState == .idle || (allowRetry && paginationState == .failed)
        guard hasMore && canLoad else { return }

        paginationState = .loading

        Task { @MainActor in
            do {
                await Task.yield()
                try await onTrigger()
                triggeredItemIds = currentTriggerIds
                paginationState = .idle
            } catch is CancellationError {
                triggeredItemIds = nil
                paginationState = .idle
            } catch {
                paginationState = .failed
            }
        }
    }
}

extension PaginatedList where Footer == EmptyView, Loading == PaginatedListLoadingView {
    init(
        items: [Item],
        hasMore: Bool,
        onTrigger: @escaping () async throws -> Void,
        @ViewBuilder itemContent: @escaping (Item) -> ItemContent,
        @ViewBuilder header: @escaping () -> Header,
        @ViewBuilder emptyView: @escaping () -> Empty
    ) {
        self.init(
            items: items,
            hasMore: hasMore,
            onTrigger: onTrigger,
            itemContent: itemContent,
            header: header,
            footer: { EmptyView() },
            loadingView: { PaginatedListLoadingView() },
            emptyView: emptyView
        )
    }
}

extension PaginatedList where Header == EmptyView, Footer == EmptyView, Loading == PaginatedListLoadingView {
    init(
        items: [Item],
        hasMore: Bool,
        onTrigger: @escaping () async throws -> Void,
        @ViewBuilder itemContent: @escaping (Item) -> ItemContent,
        @ViewBuilder emptyView: @escaping () -> Empty
    ) {
        self.init(
            items: items,
            hasMore: hasMore,
            onTrigger: onTrigger,
            itemContent: itemContent,
            header: { EmptyView() },
            footer: { EmptyView() },
            loadingView: { PaginatedListLoadingView() },
            emptyView: emptyView
        )
    }
}

struct PaginatedListLoadingView: View {
    var body: some View {
        LoadingSpinner()
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .center)
            .padding(.vertical, .space.small)
            .accessibilityLabel("Loading more trips")
    }
}

struct PaginatedListRetryView: View {
    let onRetry: () -> Void

    var body: some View {
        VStack(spacing: .space.demiXLarge) {
            Text(.paginatedListLoadMoreError)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .multilineTextAlignment(.center)

            SecondaryButton(
                .paginatedListLoadMoreRetry,
                type: .small,
                action: onRetry
            )
        }
        .frame(maxWidth: .infinity, minHeight: 44, alignment: .center)
        .accessibilityElement(children: .contain)
    }
}
