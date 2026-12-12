//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI
import OSLog

private let traceLogger = Logger(subsystem: "com.marriott.dragon.trips", category: "CurrentTripsTrace")

struct CurrentTripsView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) var navControl
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(\.snackbar) var snackbar
    @Environment(\.tripsPresenter) private var presenter

    @State private var showMissingStayTip: Bool = false
    @State private var wishlistPropertyId: String?

    var missingStayLabel: LocalizedStringResource {
        TripsMainScreen.Localizable.missingUpcomingStayLabel
    }

    var body: some View {
        PaginatedList(
            items: dataStore.currentTrips,
            hasMore: isSelected && dataStore.hasMoreCurrentTrips,
            onTrigger: {
                try await loadMoreTrips()
            },
            itemContent: { trip in
                Button {
                    navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
                } label: {
                    TripCardView()
                        .shadow(type: .shadow01)
                        .trip(trip)
                        .fixedSize(horizontal: false, vertical: true)
                }
//                .buttonStyle(.scale)
                // comment for CN-APP-3171
//                .contentShape(.contextMenuPreview, RoundedRectangle(cornerRadius: 16))
//                .contextMenu {
//                    Button("View Details") {
//                        navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
//                    }
//                    Button("Book a Stay") {
//                        viewFetcher.requestBookAnotherRoom(for: trip.property)
//                    }
//                    ShareLink(
//                        item: TripShareFormatter.formatTrip(trip),
//                        subject: Text(trip.property.name ?? "Hotel Reservation"),
//                        message: Text(TripShareFormatter.formatTrip(trip))
//                    ) {
//                        Label("Share", systemImage: "square.and.arrow.up")
//                    }
//                    Button("Save to Wishlist") {
//                        wishlistPropertyId = trip.property.id
//                    }
//                }
//                .background(.clear)
//                .cornerRadius(14)
            },
            header: {
                HStack {
                    Spacer()
                    ToolTipButton(missingStayLabel) {
                        showMissingStayTip = true
                    }
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("missingStayTooltip")
                    Spacer()
                }
            },
            emptyView: {
                EmptyTripsView(category: .current)
            }
        )
        .listRowSpacing(.space.demiXLarge)
        .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
        .contentMargins(.bottom, .space.xLarge, for: .scrollContent)
        .scrollContentBackground(.hidden)
        .scrollIndicators(.never)
        .loadTask(id: presenter.selectedTab) {
            guard isSelected else { return }
            try await dataStore.loadCurrentTripsFirstPageIfNeeded(
                requestId: "CurrentTripsView - fetchTrips"
            )
        }
        .refreshable {
            do {
                try await refreshTrips()
            } catch {
                print(error)
            }
        }
        .programmaticRefresh(isRefreshing: isInitialRefreshing)
        .sheetAdaptable(isPresented: $showMissingStayTip) {
            SheetModalView(type: .upcomingTripMissing, isPresented: $showMissingStayTip)
        }
        .sheet(item: $wishlistPropertyId) { id in
            AnyView(viewFetcher.requestPropertyWishlistSelectionView(for: id) { message in
                if let message, !message.isEmpty {
                    snackbar.show(message: message, style: .standard, actions: [.dismiss])
                }
            })
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsCurrentTrips.screenViewed
        }
    }

    private var isSelected: Bool {
        presenter.selectedTab == .current
    }

    private var isInitialRefreshing: Bool {
        guard dataStore.currentTrips.isEmpty else { return false }
        return dataStore.currentTripsLoadState == .notLoaded || dataStore.currentTripsLoadState == .loading
    }

    private func refreshTrips() async throws {
        try await dataStore.send(
            action: .fetchTrips(category: .current, segments: .currentTripCard, force: true),
            requestId: "CurrentTripsView - refresh current trips"
        )
    }

    private func loadMoreTrips() async throws {
        guard isSelected else { throw CancellationError() }

        try await dataStore.send(
            action: .fetchTrips(category: .current, segments: .currentTripCard),
            requestId: "CurrentTripsView - load more current trips"
        )
    }
}

#Preview {
    CurrentTripsView()
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
