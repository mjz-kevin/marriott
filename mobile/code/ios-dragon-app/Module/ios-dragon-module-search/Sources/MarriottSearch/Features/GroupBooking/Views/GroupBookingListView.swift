//
//  GroupBookingListView.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/17.
//

import CommonData
import CommonUI
import SwiftData
import SwiftUI

extension GroupBooking.Screen {
    struct ListView: View {
        private enum EmptyState {
            case eventEnded
            case noRoomsAvailable

            var title: LocalizedStringResource {
                switch self {
                case .eventEnded: .groupBookingEventEndedTitle
                case .noRoomsAvailable: .groupBookingNoRoomsAvailableTitle
                }
            }

            var subtitle: LocalizedStringResource {
                switch self {
                case .eventEnded: .groupBookingEventEndedSubtitle
                case .noRoomsAvailable: .groupBookingNoRoomsAvailableSubtitle
                }
            }
        }

        let event: GroupsReslinkEvent

        @Environment(SharedEnvironment.self) private var sharedEnvironment
        @State private var listItemsByListRowId: [String: SearchResults.Item] = [:]
        @State private var searchResultsViewModel = SearchResults.ViewModel()
        @State private var isLoadingItems = true

        private var sections: [PropertySection] {
            PropertySectionBuilder.sections(from: event.properties)
        }

        var body: some View {
            VStack(spacing: 0) {
                if !event.isBookable {
                    emptyStateView(.eventEnded)
                } else if event.properties.isEmpty || sections.isEmpty {
                    emptyStateView(.noRoomsAvailable)
                } else if isLoadingItems {
                    SearchResults.ListView.SkeletonCard()
                        .padding(.vertical, .space.demiXLarge)
                } else {
                    VStack(spacing: .space.large) {
                        ForEach(sections) { section in
                            sectionView(section)
                        }
                    }
                    .background(.theme.background.base)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .environment(searchResultsViewModel)
            .oneTimeTask {
                guard event.isBookable else {
                    isLoadingItems = false
                    return
                }
                await loadListItems()
            }
        }

        private func emptyStateView(_ state: EmptyState) -> some View {
            VStack(spacing: .space.demiXLarge) {
                VStack(spacing: .space.medium) {
                    Text(state.title)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)

                    Text(state.subtitle)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                        .multilineTextAlignment(.center)
                }
                .padding(.vertical, .space.xxLarge)
                .padding(.horizontal, .space.xLarge)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, .space.xLarge)
            .padding(.horizontal, .space.large)
            .background(.theme.background.card)
        }

        @ViewBuilder
        private func sectionView(_ section: PropertySection) -> some View {
            VStack(alignment: .leading, spacing: 0) {
                Text(section.title)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, .spaceRole.appMargin)
                    .padding(.top, .space.demiXLarge)
                    .padding(.bottom, .space.large)
                    .background(.theme.background.card, in: .rect)

                VStack(alignment: .leading, spacing: .space.large) {
                    ForEach(section.properties) { property in
                        if let item = listItemsByListRowId[property.id] {
                            SearchResults.ListView.ListCard(item: item)
                        }
                    }
                }
            }
        }

        @MainActor
        private func loadListItems() async {
            isLoadingItems = true
            defer { isLoadingItems = false }

            let propertyIds = Set(event.properties.map(\.propertyId))
            guard !propertyIds.isEmpty else {
                listItemsByListRowId = [:]
                return
            }

            try? await sharedEnvironment.propertyStore.fetchBasicInfo(for: propertyIds)

            var items: [String: SearchResults.Item] = [:]
            for property in event.properties {
                do {
                    let persistentIdentifier = try await sharedEnvironment.propertyStore.persistentIdentifier(
                        for: property.propertyId
                    )
                    items[property.id] = property.searchResultsItem(
                        persistentIdentifier: persistentIdentifier,
                        eventId: event.id
                    )
                } catch {
                    continue
                }
            }
            listItemsByListRowId = items
        }
    }
}

private extension GroupsReslinkEvent.RateAmount {
    var rate: Rate {
        let amount = decimalAmount
        let cash = Rate.Cash(
            net: .init(amount: amount, currency: currencyCode),
            total: .init(amount: amount, currency: currencyCode)
        )
        return Rate(category: .standard, mode: .cash(cash), status: .availableForSale)
    }
}

private extension GroupsReslinkEvent.Property {
    func searchResultsItem(
        persistentIdentifier: PersistentIdentifier,
        eventId: String
    ) -> SearchResults.Item {
        let lowestRates = startingRate.map { [$0.rate] } ?? []
        return SearchResults.Item(
            propertyId: propertyId,
            propertyPersistentId: persistentIdentifier,
            lowestRates: lowestRates,
            distance: nil,
            bookingEndDate: bookingEndDate,
            groupBookingContext: GroupBookingContext(
                eventId: eventId,
                property: self
            )
        )
    }
}
