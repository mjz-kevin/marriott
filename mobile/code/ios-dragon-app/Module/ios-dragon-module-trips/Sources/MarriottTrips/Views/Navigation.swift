//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 1/9/25.
//

import SwiftUI
import Common
import CommonData
import CommonUI

protocol NavigationDestination: Hashable, Identifiable { }

extension NavigationDestination {
    var id: Self {
        return self
    }
}

/// Navigation tags for marking subpath positions
enum NavigationTag: Hashable {
    case beforeAwards(tripId: String)

    var tag: AnyHashable {
        return self
    }
}

/// Top-level navigation destinations from the Trips landing screen.
enum TripsDestination: NavigationDestination {
    /// The view for the provided `TripDestination`  within the context of the provided `Trip`.
    case tripContainer(rootDestination: TripDestination, with: Trip)
    /// Trip detail loaded by confirmation number (used for cross-module navigation, e.g. post-booking)
    case tripDetailByConfirmationNumber(String)
    /// Find reservation view
    case findReservation

    case webView(url: URL)

    case hotelBillUnavailable(propertyName: String?, hotelContact: String, reason: HotelBillUnavailableScreen.Reason)
}

/// Navigation destinations in the context of the environment `Trip`.
enum TripDestination: NavigationDestination {
    /// Trip details view
    case details
    /// Trip updates view
    case updates
    /// Payment card details view
    case cardDetails
    case paymentEdit(paymentMethod: PaymentMethodInfo?, totalCount: Int)
    /// Reservation details view
    case yourReservation

    case checkIn
    
    case checkInConfirmation(manifest: CheckInManifest)
    /// Check-out view
    case checkOut
    /// Check-out confirmation
    case checkOutConfirmation(email: String)
    /// Service request view
    case serviceRequests
    /// Mobile key view
    case mobileKey
    /// Reservation details view
    case reservationDetails

    case upsells

    case awards(isFromNotificationScreen: Bool)

    case modifyReservation
    
    case notifications(isFromAward: Bool)

}

enum ExternalDestination: NavigationDestination {
    case hotelDetailsView(property: Property)
    case roomDetailsView(productId: String?, roomName: String?, roomDescription: String?, property: Property)
    case roomListView(trip: Trip)
    case awardRoomDetailsView(option: AwardOption, property: Property)
    case parkingAndTransitView(property: Property)
    case spaView(property: Property)
    case fitnessView(property: Property)
    case golfView(property: Property)
    case attractionsView(property: Property)
    case diningListView(property: Property)
    case restaurantDetailsView(restaurant: PropertyRestaurant, property: Property)
    case loyaltyBenefitsView(tier: LoyaltyTier?)
}

/// A container view that manages navigation for destinations within the scope of a single `Trip`.
///
/// `TripContainerView` establishes a shared `Trip` context and renders the appropriate root view
/// of the container based on the provided `TripDestination`.
struct TripContainerView: View {
    let trip: Trip
    let rootDestination: TripDestination

    var body: some View {
        viewForDestination(rootDestination)
            .trip(trip)
            .navigationDestination(for: TripDestination.self) { destination in
                viewForDestination(destination)
                    .trip(trip)
            }
    }

    @ViewBuilder func viewForDestination(_ destination: TripDestination) -> some View {
        switch destination {
        case .details:
            TripDetailsScreen()
        case .updates:
            EmptyView()
        case .cardDetails:
            PaymentMethodSelectScreen()
        case .paymentEdit(let paymentMethod, let totalCount):
            PaymentMethodEditScreen(paymentMethodInfo: paymentMethod, totalCardCount: totalCount)
        case .yourReservation:
            YourReservationScreen()
        case .checkIn:
            CheckInScreen()
        case .checkInConfirmation(let manifest):
            CheckInConfirmationScreen(manifest: manifest)
        case .checkOut:
            CheckOutScreen()
        case .checkOutConfirmation(let email):
            CheckOutConfirmationScreen(email: email)
        case .serviceRequests:
            RequestServicesScreen()
        case .mobileKey:
            EmptyView()
        case .reservationDetails:
            ReservationDetailsScreen()
        case .modifyReservation:
            ReservationDetailsScreen()
        case .upsells:
            UpsellsScreen()
        case .awards(let isFromNotificationScreen):
            AwardsScreen(isFromNotificationScreen: isFromNotificationScreen)
        case .notifications(let isFromAward):
            NotificationsScreen(isFromAward: isFromAward)
        }
    }

}

struct TripsNavigationDestinations: ViewModifier {
    @Environment(\.viewFetcher) var viewFetcher

    func body(content: Content) -> some View {
        content
            .navigationDestination(for: TripsDestination.self) { destination in
                switch destination {
                case .findReservation:
                    FindReservationScreen()
                case .tripContainer(let tripRoute, let trip):
                    TripContainerView(trip: trip, rootDestination: tripRoute)
                case .tripDetailByConfirmationNumber(let confirmationNumber):
                    TripDetailByConfirmationNumberView(confirmationNumber: confirmationNumber)
                case .webView(let url):
                    WrappedWebView(url: url)
                case .hotelBillUnavailable(let propertyName, let hotelContact, let reason):
                    HotelBillUnavailableScreen(
                        propertyName: propertyName,
                        hotelContact: hotelContact,
                        reason: reason
                    )
                }
            }
            .navigationDestination(for: ExternalDestination.self) { destination in
                switch destination {
                case .hotelDetailsView(let property):
                    viewFetcher.hotelDetailsView(for: property)
                case .roomDetailsView(let productId, let roomName, let roomDescription, let property):
                    viewFetcher.roomDetailsView(for: productId, roomName: roomName, roomDescription: roomDescription, at: property)
                case .awardRoomDetailsView(let option, let property):
                    viewFetcher.roomDetailsView(for: option, at: property)
                case .parkingAndTransitView(let property):
                    viewFetcher.parkingAndTransitView(for: property)
                case .spaView(let property):
                    viewFetcher.spaView(for: property)
                case .fitnessView(let property):
                    viewFetcher.fitnessView(for: property)
                case .golfView(let property):
                    viewFetcher.golfView(for: property)
                case .attractionsView(let property):
                    viewFetcher.attractionsView(for: property)
                case .diningListView(let property):
                    viewFetcher.diningListView(for: property)
                case .restaurantDetailsView(let restaurant, let property):
                    viewFetcher.restaurantDetailsView(for: restaurant, at: property)
                case .loyaltyBenefitsView(let tier):
                    viewFetcher.loyaltyBenefitsView(tier: tier)
                case .roomListView(let trip):
                    viewFetcher.roomListView(trip: trip)
                }
            }
    }
    
}

extension View {
    func tripsNavigationDestinations() -> some View {
        modifier(TripsNavigationDestinations())
    }
}
