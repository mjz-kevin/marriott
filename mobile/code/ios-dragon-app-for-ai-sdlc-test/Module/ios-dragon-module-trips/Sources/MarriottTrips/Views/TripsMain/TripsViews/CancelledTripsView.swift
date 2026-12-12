//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct CancelledTripsView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) private var navControl
    @Environment(\.tripsPresenter) private var presenter
    @State private var isInitialRefreshing = false

    var body: some View {
        PaginatedList(
            items: dataStore.cancelledTrips,
            hasMore: isSelected && dataStore.hasMoreCancelledTrips,
            onTrigger: {
                try await loadMoreTrips()
            },
            itemContent: { trip in
                TripCardView()
                    .trip(trip)
                    .disabled(true)
                    .onTapGesture {
                        navControl.push(ExternalDestination.hotelDetailsView(property: trip.property))
                    }
            },
            emptyView: {
                EmptyTripsView(category: .cancelled)
            }
        )
        .listRowSpacing(.space.demiXLarge)
        .contentMargins(.top, .space.demiXLarge, for: .scrollContent)
        .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
        .contentMargins(.bottom, .space.xLarge, for: .scrollContent)
        .scrollContentBackground(.hidden)
        .scrollIndicators(.never)
        .loadTask(id: presenter.selectedTab) {
            guard isSelected else { return }
            isInitialRefreshing = dataStore.cancelledTrips.isEmpty
            defer { isInitialRefreshing = false }

            if dataStore.shouldRefreshCancelledTrips {
                try await refreshTrips()
                return
            }
            guard dataStore.cancelledTrips.isEmpty else { return }
            try await dataStore.send(
                action: .fetchTrips(category: .cancelled, segments: .cancelledTripCard),
                requestId: "CancelledTripsView - fetch cancelled trips"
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
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsCancelledTrips.screenViewed
        }
    }

    private var isSelected: Bool {
        presenter.selectedTab == .cancelled
    }
    
    private func refreshTrips() async throws {
        try await dataStore.send(
            action: .fetchTrips(category: .cancelled, segments: .cancelledTripCard, force: true),
            requestId: "CancelledTripsView - refresh cancelled trips"
        )
    }

    private func loadMoreTrips() async throws {
        guard isSelected else { throw CancellationError() }

        try await dataStore.send(
            action: .fetchTrips(category: .cancelled, segments: .cancelledTripCard),
            requestId: "CancelledTripsView - load more cancelled trips"
        )
    }
}

//fileprivate struct CanceledTripRowView: View {
//    @Environment(\.colorTheme) var theme
//    let trip: Trip
//    
//    var body: some View {
//        VStack(alignment: .leading) {
//            Text(trip.property.name ?? "")
//                .textStyle(.subtitleMedium)
//                .foregroundStyle(.theme.text.default)
//                .padding(.top, SpaceToken.spaceSmall.size)
//            
//            HStack(alignment: .top) {
//                VStack(alignment: .leading, spacing: 2) {
//                    Text(trip.formattedStayDates)
//                        .textStyle(.bodySmall)
//                        .foregroundStyle(.theme.text.alternate)
//
//                    Text(ReservationDetailsScreen.Localizable.confirmationNumber(trip.confirmationNumber))
//                        .textStyle(.bodySmall)
//                        .foregroundStyle(.theme.text.alternate)
//                    
//                    if let cancellationNumber = trip.cancellationNumber {
//                        Text("Cancellation No. \(cancellationNumber)")
//                            .textStyle(.bodySmall)
//                            .foregroundStyle(.theme.text.alternate)
//                    }
//                }
//                
//                Spacer()
//                
//                Image(icon: .system(type: .arrow_right))
//                
//            }
//            .onTapGesture {
//                // 
//            }
//        }
//        .padding(.horizontal, 32)
//        .padding(.top, SpaceToken.demiXLarge.size)
//    }
//}

#Preview {
    CancelledTripsView()
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
