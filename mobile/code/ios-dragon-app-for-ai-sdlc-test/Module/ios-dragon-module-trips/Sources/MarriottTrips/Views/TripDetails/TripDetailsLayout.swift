//
//  TripDetailLayout.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/19/25.
//

extension Trip {
    var detailsLayout: DetailsLayout {
        DetailsLayout(trip: self)
    }

    struct DetailsLayout {
        let trip: Trip
    }
}

extension Trip.DetailsLayout {
    // MARK: - Card Section Types
    
    enum ScreenSection: Identifiable {
        var id: Self { self }
        case stay
        case loyalty
        case hotel
        case reservation
        case offer
    }
    
    enum StaySectionItem: Identifiable {
        var id: Self { self }
        case message
        case checkInOutButton
        case dates
        case roomNumbers
        case quickActions
    }
    
    enum HotelSectionItem: Identifiable {
        var id: Self { self }
        case dining
        case activities
        case linkList
    }

    enum HotelActivities: Identifiable, Hashable {
        var id: Self { self }
        case spa
        case golf
        case fitness
        case attractions
    }
    
    enum HotelLinkListItem: Identifiable {
        var id: Self { self }
        case hotelDetails
        case parkingAndTransit
        case planYourStay
    }
    
    enum ReservationLinkListItem: Identifiable {
        var id: Self { self }
        case requestUpgrade
        case modifyOrCancelReservation
    }
    
    enum StayMessage: Identifiable {
        var id: Self { self }
        case lookingForward
        case timeToCheckIn
        case seeYouSoon
        case enjoyYourStay
        case weMissYou
        case visitUsAgain
    }
    
    var availableQuickActions: [QuickAction] {
        let actions: [QuickAction?] = switch trip.phase {
        case .future, .preArrival:
            [
                trip.property.phoneNumber != nil ? .callUs : nil,
                .addToCalendar,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
//                .reserveAnUberRide,
                .addToWishlist,
//                .share
            ]
        case .checkInEligible, .checkInModifiable:
            [
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                trip.property.phoneNumber != nil ? .callUs : nil,
//                .reserveAnUberRide,
                .addToCalendar,
                .addToWishlist,
//                .share
            ]
        case .dayOfArrival, .inStay:
            [
                trip.stay.mobileKeyService.keyStatus == .ready ? .unlockDoor : nil,
//                (trip.stay.mobileKeyService.keyStatus != .ready && trip.stay.mobileKeyService.isEligible) ? .requestMobileKey : nil,
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                trip.stay.isMobileDiningEnabled ? .orderFood : nil,
//                .reserveAnUberRide,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                trip.property.phoneNumber != nil ? .callUs : nil,
                .addToWishlist,
//                .share,
                .addToCalendar
            ]
        case .checkOutEligible, .checkedOut:
            [
//                trip.stay.mobileKeyService.keyStatus == .ready ? .unlockDoor : nil,
//                (trip.stay.mobileKeyService.keyStatus != .ready && trip.stay.mobileKeyService.isEligible) ? .requestMobileKey : nil,
//                .reserveAnUberRide,
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                trip.stay.isMobileDiningEnabled ? .orderFood : nil,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                trip.property.phoneNumber != nil ? .callUs : nil,
                .addToWishlist,
//                .share,
                .addToCalendar
            ]
        case .past, .cancelled, .unknown:
            []
        }

        return actions.compactMap { $0 }
    }
    
    var sections: [ScreenSection] {
        switch trip.phase {
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .past, .cancelled, .unknown:
            [.stay, .loyalty, .reservation, .hotel, .offer]
        case .dayOfArrival, .inStay, .checkOutEligible, .checkedOut:
            [.stay, .loyalty, .hotel, .reservation, .offer]
        }
    }
    
    var staySectionItems: [StaySectionItem] {
        let items: [StaySectionItem?] = switch trip.phase {
        case .future:
            [
                stayMessage != nil ? .message : nil,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .preArrival:
            [
                stayMessage != nil ? .message : nil,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .checkInEligible:
            [
                stayMessage != nil ? .message : nil,
                .checkInOutButton,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .checkInModifiable:
            [
                stayMessage != nil ? .message : nil,
                .checkInOutButton,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .dayOfArrival:
            [
                stayMessage != nil ? .message : nil,
                trip.stay.rooms.isEmpty ? .checkInOutButton : nil,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .inStay:
            [
                stayMessage != nil ? .message : nil,
                .dates,
                !trip.stay.rooms.isEmpty ? .roomNumbers : nil,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .checkOutEligible:
            [
                stayMessage != nil ? .message : nil,
                .checkInOutButton,
                .dates,
                !trip.stay.rooms.isEmpty ? .roomNumbers : nil,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .checkedOut:
            [
                stayMessage != nil ? .message : nil,
                .dates,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .past:
            [
                stayMessage != nil ? .message : nil,
                .dates
            ]
        case .cancelled:
            [
                .dates
            ]
        case .unknown:
            [
                stayMessage != nil ? .message : nil,
                trip.stay.rooms.isEmpty ? .checkInOutButton : nil,
                .dates,
                !trip.stay.rooms.isEmpty ? .roomNumbers : nil,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        }

        return items.compactMap { $0 }
    }
    
    var hotelSectionItems: [HotelSectionItem] {
        let items: [HotelSectionItem?] = switch trip.phase {
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival, .inStay, .checkOutEligible, .checkedOut, .past, .unknown:
            [
//                !trip.property.restaurants.isEmpty ? .dining : nil,
                .dining,
                !availableActivities.isEmpty ? .activities : nil,
                !hotelLinkListItems.isEmpty ? .linkList : nil
            ]
        case .cancelled:
            [
//                !trip.property.restaurants.isEmpty ? .dining : nil,
                .dining,
                !availableActivities.isEmpty ? .activities : nil
            ]
        }

        return items.compactMap { $0 }
    }


    var availableActivities: [HotelActivities] {
        let activities: [HotelActivities?] = [
            trip.property.hasSpa ? .spa : nil,
            trip.property.hasFitness ? .fitness : nil,
            trip.property.hasAttractions ? .attractions : nil
        ]

        return activities.compactMap { $0 }
    }
    
    var hotelLinkListItems: [HotelLinkListItem] {
        [.hotelDetails, .parkingAndTransit, .planYourStay]
    }

    /// Room description, hero image, and guest count from `updateTrip` segments `.room` and `.guestInfo`.
    var isReservationSummaryLoaded: Bool {
        let hasRoomDescription = trip.room.fullDisplayText?.isEmpty  == false
        let hasRoomImage = !trip.room.images.isEmpty
        let hasGuestCount = trip.guestInfo.numberInParty != nil
        return hasRoomDescription && hasRoomImage && hasGuestCount
    }
    
    var reservationLinkListItems: [ReservationLinkListItem] {
        let items: [ReservationLinkListItem?] = switch trip.phase {
        case .future, .preArrival, .checkInEligible, .checkInModifiable:
            [
                trip.showAwardUpgradeEntry ? .requestUpgrade : nil,
                trip.reservationDetailsLayout.showsModifyOrCancelEntry ? .modifyOrCancelReservation : nil
            ]
        case .dayOfArrival, .inStay, .checkOutEligible:
            [
                trip.reservationDetailsLayout.showsModifyOrCancelEntry ? .modifyOrCancelReservation : nil
            ]
        case .checkedOut, .past, .cancelled, .unknown:
            []
        }

        return items.compactMap { $0 }
    }
    
    var stayMessage: StayMessage? {
        switch trip.phase {
        case .future, .preArrival:
            return .lookingForward
        case .checkInEligible:
            return .timeToCheckIn
        case .checkInModifiable, .dayOfArrival:
            return .seeYouSoon
        case .inStay:
            return .enjoyYourStay
        case .checkOutEligible, .past:
            return .weMissYou
        case .checkedOut:
            return .visitUsAgain
        case .cancelled:
            return nil
        case .unknown:
            return nil
        }
    }
    
    
}
