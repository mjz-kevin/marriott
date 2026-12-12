//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct PastTripsView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @State var showMissingStayTip: Bool = false
    @State private var isInitialRefreshing = false

    var missingStayLabel: LocalizedStringResource {
        TripsMainScreen.Localizable.missingPastStayLabel
    }

    var body: some View {
        PaginatedList(
            items: dataStore.pastTrips,
            hasMore: false,
            onTrigger: {},
            itemContent: { trip in
                PastTripCardView(trip: trip)
                    .shadow(type: .shadow02)
                    .fixedSize(horizontal: false, vertical: true)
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
                EmptyTripsView(category: .past)
            }
        )
        .listRowSpacing(.space.demiXLarge)
        .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
        .contentMargins(.bottom, .space.xLarge, for: .scrollContent)
        .scrollContentBackground(.hidden)
        .scrollIndicators(.never)
        .loadTask {
            isInitialRefreshing = dataStore.pastTrips.isEmpty
            defer { isInitialRefreshing = false }

            try await dataStore.send(
                action: .fetchPastTrips(force: true),
                requestId: "PastTripsView - fetchPastTrips"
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
            SheetModalView(type: .pastTripMissing, isPresented: $showMissingStayTip)
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsPastTrips.screenViewed
        }
    }

    private func refreshTrips() async throws {
        try await dataStore.send(
            action: .fetchPastTrips(force: true),
            requestId: "PastTripsView - refresh past trips"
        )
    }
}
