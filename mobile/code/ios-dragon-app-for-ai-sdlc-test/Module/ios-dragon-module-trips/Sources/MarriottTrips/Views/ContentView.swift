//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/18/24.
//

import SwiftUI
import UXL
import CommonUI
import UXL
import CommonData

@MainActor
private struct TripsPresenterKey: @preconcurrency EnvironmentKey {
    static let defaultValue = TripsPresenter()
}

@MainActor
private struct ScrollViewProxyKey: @preconcurrency EnvironmentKey {
    static let defaultValue: ScrollViewProxy? = nil
}

extension EnvironmentValues {
    var tripsPresenter: TripsPresenter {
        get { self[TripsPresenterKey.self] }
        set { self[TripsPresenterKey.self] = newValue }
    }

    var scrollViewProxy: ScrollViewProxy? {
        get { self[ScrollViewProxyKey.self] }
        set { self[ScrollViewProxyKey.self] = newValue }
    }
}

struct ContentView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.authEnvironment) private var authEnvironment
    @Environment(\.viewFetcher) private var viewFetcher

    @State private var tripsPresenter = TripsPresenter()
    @State private var userDefaults = UserDefaults.standard
    @State private var navigationControl = BonvoyNavigationControl()

    var body: some View {
        ScrollViewReader { proxy in
            BonvoyNavigationStack(navigationControl: $navigationControl) {
                VStack {
                    if dataStore.authenticationState.guestData != nil {
                        TripsMainScreen()
                    } else {
                        LoggedOutScreen()
                    }
                }
                .defaultAppStorage(userDefaults)
                .task(id: authEnvironment.guestDataState.guestData?.customerId) {
                    if let customerId = authEnvironment.guestDataState.guestData?.customerId {
                        userDefaults = UserDefaults(suiteName: "user_\(customerId)") ?? .standard
                    } else {
                        userDefaults = .standard
                    }
                }
                .tripsNavigationDestinations()
            }
            .environment(\.tripsPresenter, tripsPresenter)
            .loadTask {
                for await tab in tripsPresenter.switchTripsListTabStream {
                    tripsPresenter.selectedTab = tab
                }
            }
            .loadTask {
                for await tripId in tripsPresenter.scrollToTripCardsStream {
                    guard let trip = dataStore.trip(id: tripId) else { continue }
                    if tripsPresenter.selectedTab != trip.category {
                        tripsPresenter.selectedTab = trip.category
                        try? await Task.sleep(for: .milliseconds(300))
                    }
                    withAnimation(.smooth) {
                        proxy.scrollTo(tripId, anchor: .center)
                    }
                }
            }
        }
    }
}

#Preview {
    ContentView()
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
