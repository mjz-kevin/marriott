//
//  ViewFetcher.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/27/25.
//

import SwiftUI
import Common
import CommonData

@MainActor
final class ViewFetcher {
    private let delegate: (any TripsModuleDelegate)?

    init(delegate: (any TripsModuleDelegate)? = nil) {
        self.delegate = delegate
    }

    // MARK: - Public Methods
    
    func requestNewReservation() {
        delegate?.requestNewReservation()
    }
    
    func requestAddFavorite(for property: Property, value: Bool) {
        if let delegate, let propertyData = property.data {
            delegate.requestAddFavorite(for: propertyData, value: value)
        }
    }
    
    func requestBookAnotherRoom(for property: Property) {
        if let delegate, let propertyData = property.data {
            delegate.requestBookAnotherRoom(for: propertyData)
        }
    }

    func requestBookAnotherRoom(for propertyData: PropertyData) {
        delegate?.requestBookAnotherRoom(for: propertyData)
    }
    
    func requestModifyBooking(confirmationNumber: String, property: Property, type: BookingModificationType) {
        if let delegate, let propertyData = property.data {
            delegate.requestModifyBooking(confirmationNumber: confirmationNumber, property: propertyData, type: type)
        }
    }

    @ViewBuilder
    func loyaltyBenefitsView(tier: LoyaltyTier? = nil) -> some View {
        if let delegate {
            AnyView(delegate.requestLoyaltyBenefitsView(tier: tier))
        }
    }

    @ViewBuilder
    func parkingAndTransitView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestParkingAndTransitView(for: propertyData))
        }
    }

    @ViewBuilder
    func hotelDetailsView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestHotelDetailsView(for: propertyData))
        }
    }

    @ViewBuilder
    func spaView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestSpaView(for: propertyData))
        }
    }

    @ViewBuilder
    func fitnessView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestFitnessView(for: propertyData))
        }
    }

    @ViewBuilder
    func attractionsView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestAttractionsView(for: propertyData))
        }
    }

    @ViewBuilder
    func golfView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestGolfView(for: propertyData))
        }
    }

    @ViewBuilder
    func roomDetailsView(for productId: String?, roomName: String?, roomDescription: String?, at property: Property) -> some View {
        if let delegate, let productId = productId, let propertyData = property.data {
            AnyView(delegate.requestRoomDetailsView(for: productId, roomDescription: roomDescription, roomName: roomName, at: propertyData, roomTypeDetails: []))
        }
    }

    @ViewBuilder
    func roomDetailsView(for option: AwardOption, at property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestRoomDetailsView(for: nil, roomDescription: option.description, roomName: option.name, at: propertyData, roomTypeDetails: option.roomTypeDetails))
        }
    }

    @ViewBuilder
    func roomListView(trip: Trip) -> some View {
        if let delegate,
           let propertyData = trip.property.data {
            let confirmationNumber = trip.confirmationNumber
            let orderRevisionNumber = trip.orderRevisionNumber
            let reservationRevisionNumber = trip.reservation.revisionNumber
            let arrivalDate = trip.arrivalDate.formatted(.init(for: .dateTime))
            let departureDate = trip.departureDate.formatted(.init(for: .dateTime))
            let roomsAndGuests = RoomsAndGuestsData(roomsCount: trip.numberOfRooms ?? 1, adultsCount: trip.guestInfo.numberOfAdults ?? 1, childrenCount: trip.guestInfo.numberOfChildren ?? 0)
            AnyView(
                delegate.requestRoomListView(
                    for: propertyData,
                    confirmationNumber: confirmationNumber,
                    orderRevisionNumber: orderRevisionNumber,
                    reservationRevisionNumber: reservationRevisionNumber,
                    arrivalDate: arrivalDate,
                    departureDate: departureDate,
                    roomName: trip.room.name ?? "",
                    roomDesc: trip.room.description ?? "",
                    roomsAndGuests: roomsAndGuests
                )
            )
        }
    }
    
    @ViewBuilder
    func diningCarouselView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestDiningCarouselView(for: propertyData))
        }
    }
    
    @ViewBuilder
    func diningListView(for property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestDiningListView(for: propertyData))
        }
    }

    @ViewBuilder
    func restaurantDetailsView(for restaurant: PropertyRestaurant, at property: Property) -> some View {
        if let delegate, let propertyData = property.data {
            AnyView(delegate.requestRestaurantDetailsView(for: restaurant, at: propertyData))
        }
    }
    
    func requestIsPropertyInWishlist(propertyId: String) async -> Bool {
        await (delegate as? PropertyWishlistManager)?.isPropertyInWishlist(propertyId: propertyId) ?? false
    }
    
    func requestPropertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View {
        (delegate as? PropertyWishlistManager)?.propertyWishlistSelectionView(for: propertyId, completion: completion) ?? EmptyView()
    }
}

// MARK: - Environment

@MainActor
private struct ViewFetcherKey: @preconcurrency EnvironmentKey {
    static let defaultValue = ViewFetcher()
}

extension EnvironmentValues {
    var viewFetcher: ViewFetcher {
        get { self[ViewFetcherKey.self] }
        set { self[ViewFetcherKey.self] = newValue }
    }
}
