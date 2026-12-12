//
//  TripCardQuickActionsView.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/16/2025.
//

import SwiftUI
import CommonUI
import UIKit

struct TripCardQuickActionsView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(Trip.self) var trip
    @Environment(\.navControl) var navControl
    @Environment(\.hotelBrand) var brandColor
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(\.analytics) var analytics

    @State private var showCallUsDialog = false
    @State private var showGetDirectionsDialog = false
    @State private var showChat = false

    enum DisplayStyle {
        case grid
        case list
    }

//    var displayStyle: DisplayStyle {
//        trip.card.quickActionsLayout
//        return .grid
////        switch trip.card.quickActionDisplayStyle {
////        case .grid:
////            return .grid
////        case .list:
////            return .list
////        }
//    }
    
    var quickActions: [QuickAction] {
        trip.cardLayout.availableQuickActions
    }
    
    var body: some View {
        Group {
            switch trip.cardLayout.quickActionsLayout {
            case .grid where !quickActions.isEmpty:
                gridLayout
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("gridLayout")
            case .list where !quickActions.isEmpty:
                listLayout
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("listLayout")
            default:
                EmptyView()
            }
        }
        .buttonStyle(.scale)
        .confirmationDialog(
            Text(QuickAction.callUs.title),
            isPresented: $showCallUsDialog,
            titleVisibility: .visible
        ) {
            ForEach(trip.property.phoneNumbers, id: \.self) { phoneNumber in
                Button("呼叫 \(phoneNumber)") {
                    callPhone(phoneNumber)
                }
            }
        }
        .openInMaps(isPresent: $showGetDirectionsDialog, location: trip.property.mapLocationInfo)
        .sheet(isPresented: $showChat) {
            ChatScreenContainerView()
        }
    }

    @ViewBuilder
    private var gridLayout: some View {
        let firstRowActions = Array(quickActions.prefix(3))
        let secondRowActions = Array(quickActions.dropFirst(3).prefix(3))

        Grid(alignment: .top, horizontalSpacing: .space.large, verticalSpacing: .space.large) {
            GridRow(alignment: .top) {
                ForEach(firstRowActions) { action in
                    actionButton(for: action)
                        .frame(maxWidth: .infinity)
                        .accessibilityIdentifier("\(action)Button")
                }
            }
            GridRow(alignment: .top) {
                ForEach(secondRowActions) { action in
                    actionButton(for: action)
                        .frame(maxWidth: .infinity)
                        .accessibilityIdentifier("\(action)Button")
                }
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.spaceRole.cardMarginDefault)
        .background(.theme.background.card)
    }

    @ViewBuilder
    private var listLayout: some View {
        ListStack {
            ForEach(quickActions, id: \.self) { action in
                listItem(for: action)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("\(action)Button")
                    .padding(.horizontal, .spaceRole.cardMarginDefault)
                    .padding(.vertical, .space.large)
                    .id(action)
            }
        }
        .listStackStyle(.separatedList)
        .background(.theme.background.card)
    }

    @ViewBuilder
    private func listItem(for action: QuickAction) -> some View {
        switch action {
        case .share:
            TripShareLink {
                ListLink(action.title, leadingIcon: action.icon) { }
                    .disabled(true)
            }
        default:
            ListLink(action.title, leadingIcon: action.icon) {
                perform(action)
            }
        }
    }

    @ViewBuilder
    private func actionButton(for action: QuickAction) -> some View {
        switch action {
        case .share:
            TripShareLink {
                CircularQuickActionCardView(
                    icon: action.icon,
                    title: action.title,
                    type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint
                )
            }
        default:
            Button {
                perform(action)
            } label: {
                CircularQuickActionCardView(
                    icon: action.icon,
                    title: action.title,
                    type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint
                )
            }
        }
    }

//    var quickActions: [QuickAction] {
//        switch trip.stay.reservationStatus {
//        case .checkedInHouse:
//            return [.tripDetails, .mobileKey, .requestServices,
//                    .message, .getDirections, .checkOut]
//        case .preArrival:
//            return [.tripDetails, .checkIn, .modifyReservation,
//                    .requestUpgrade, .getDirections, .callUs]
//        default:
//            return Array(QuickAction.allCases.prefix(6))
//        }
//        []
//    }
    
    func perform(_ action: QuickAction) {
        trackQuickAction(action)
        switch action {
        case .tripDetails:
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .details,
                    with: trip
                )
            )
        case .mobileKey:
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .mobileKey,
                    with: trip
                )
            )
        case .requestServices:
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .serviceRequests,
                    with: trip
                )
            )
        case .message:
            showChat = true
        case .getDirections:
            showGetDirectionsDialog = true
        case .checkIn:
            navControl.startSubpath(tag: "TripDetailsWillCheckin")
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .checkIn,
                    with: trip
                )
            )
        case .checkOut:
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .checkOut,
                    with: trip
                )
            )
        case .callUs:
            let phones = trip.property.phoneNumbers
            if phones.count == 1, let phone = phones.first {
                callPhone(phone)
            } else {
                showCallUsDialog = true
            }
        case .share:
            // Handled by TripShareButton directly
            break
        case .modifyReservation:
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .reservationDetails,
                    with: trip
                )
            )
        case .requestUpgrade:
            navControl.startSubpath(tag: NavigationTag.beforeAwards(tripId: trip.id).tag)
            navControl.push(
                TripsDestination.tripContainer(
                    rootDestination: .awards(isFromNotificationScreen: false),
                    with: trip
                )
            )
        default:
            // Handle other actions that aren't used in TripCard
            break
        }
    }

    private func trackQuickAction(_ action: QuickAction) {
        guard trip.category == .current else { return }
        
        switch action {
        case .share:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.share(trip))
        case .callUs:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.call(trip))
        case .getDirections:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.map(trip))
        case .modifyReservation:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.modifyReservation(trip))
        case .checkOut:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.checkout(trip))
        case .requestServices:
            analytics.track(event: TripsAnalytics.TripsCurrentTrips.serviceRequest(trip))
        default:
            break
        }
    }

    private func callPhone(_ phoneNumber: String) {
        guard let url = URL(string: "tel://\(phoneNumber)"),
              UIApplication.shared.canOpenURL(url) else { return }
        UIApplication.shared.open(url)
    }


}

// MARK: - Localizable

extension TripCardQuickActionsView {
    struct Localizable {
        static var openInMaps: LocalizedStringResource {
            return .init(
                "open_in_maps",
                defaultValue: "Open in Maps",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Confirmation dialog option to open address in Maps app"
            )
        }

        static var copyAddress: LocalizedStringResource {
            return .init(
                "copy_address",
                defaultValue: "Copy Address",
                table: "Trips Main",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Confirmation dialog option to copy address to clipboard"
            )
        }
    }
}

#Preview("Future Trip") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.future)
        .hotelBrand(.fairfield)
}

#Preview("Pre-Arrival") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.preArrival)
        .hotelBrand(.sheraton)
}

#Preview("Check-In Eligible") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInEligible)
        .hotelBrand(.westin)
}

#Preview("Check-In Modifiable") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInModifiable)
        .hotelBrand(.fourPoints)
}

#Preview("Day of Arrival") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.dayOfArrival)
        .hotelBrand(.courtyard)
}

#Preview("In Stay") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.inStay)
        .hotelBrand(.sheraton)
}

#Preview("Check-Out Eligible") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkOutEligible)
        .hotelBrand(.stRegis)
}

#Preview("Checked Out") {
    TripCardQuickActionsView()
        .previewLocale("en_US", showControl: true)
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkedOut)
        .hotelBrand(.acHotels)
}

// MARK: - Trip.Card Extension (from CurrentTripCardView)

extension Trip.CardLayout {
    // Quick actions properties are defined in CurrentTripCardView.swift
}
