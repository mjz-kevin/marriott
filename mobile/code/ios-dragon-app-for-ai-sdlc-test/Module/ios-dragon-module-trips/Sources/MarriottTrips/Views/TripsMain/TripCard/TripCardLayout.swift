//
//  TripCardLayout.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/19/25.
//

import Foundation

// MARK: - Trip Card View Logic

extension Trip {
    var cardLayout: CardLayout {
        CardLayout(trip: self)
    }

    struct CardLayout {
        let trip: Trip
    }
}

extension Trip.CardLayout {
    // MARK: - Card Section Types

    enum Section {
        case hero
        case tripSummary
        case roomNumbers
        case quickActions
    }
    
    enum OverlayButton {
        case favorite
        case notifications
        case none
    }

    enum HeroLayout {
        case standard
        case detailed
        case compact
        case none
    }

    enum QuickActionsLayout {
        case list
        case grid
        case none
    }

    var heroLayout: HeroLayout {
        switch trip.phase {
        case .inStay, .checkOutEligible, .checkedOut:
            return .detailed
        case .past, .unknown:
            return .compact
        case .cancelled:
            return .none
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival:
            return .standard
        }
    }

    var quickActionsLayout: QuickActionsLayout {
        switch trip.phase {
        case .inStay, .checkOutEligible, .checkedOut:
            return .grid
        case .cancelled, .unknown:
            return .none
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival, .past:
            return .list
        }
    }
    
    var overlayButton: OverlayButton {
        switch trip.phase {
        case .past:
            return .favorite
        case .cancelled, .unknown:
            return .none
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival, .inStay, .checkOutEligible, .checkedOut:
            return .notifications
        }
    }

    // MARK: - Sections Configuration

    var sections: [Section] {
        let sections: [Section?] = switch trip.phase {
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival:
            [
                .hero,
                .tripSummary,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .inStay, .checkOutEligible, .checkedOut:
            [
                .hero,
                !trip.stay.rooms.isEmpty ? .roomNumbers : nil,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .past:
            [
                .hero,
                .tripSummary,
                !availableQuickActions.isEmpty ? .quickActions : nil
            ]
        case .cancelled:
            [
                .tripSummary
            ]
        case .unknown:
            [
                .hero,
                .tripSummary
            ]
        }

        return sections.compactMap { $0 }
    }

    // MARK: - Main Card Properties
    
    var isConfirmationNumberLabelVisible: Bool {
        switch trip.phase {
        case .future, .preArrival, .checkInEligible, .checkInModifiable, .dayOfArrival:
            return true
        case .inStay, .checkOutEligible, .checkedOut:
            return trip.stay.checkInStatus < .checkedInMobile
        case .cancelled, .unknown:
            return true
        case .past:
            return false
        }
    }

    var isRoomDescriptionLabelVisible: Bool {
        switch trip.phase {
        case .past, .cancelled:
            return false
        default:
            return true
        }
    }

    var isCancellationNumberLabelVisible: Bool {
        return trip.phase == .cancelled || trip.phase == .unknown
    }

    var isPointsEarnedLabelVisible: Bool {
        return trip.phase == .past
    }

    var statusBadgeText: LocalizedStringResource? {
        // TODO: Remove debug text and implement proper badge logic
        return LocalizedStringResource(stringLiteral: String(describing: trip.phase))
    }

    var availableQuickActions: [QuickAction] {
        let actions: [QuickAction?] = switch trip.phase {
        case .future:
            [
                trip.isModifiable ? .modifyReservation : nil,
                trip.showAwardUpgradeEntry ? .requestUpgrade : nil
            ]
        case .preArrival:
            [
                trip.isModifiable ? .modifyReservation : nil,
                trip.showAwardUpgradeEntry ? .requestUpgrade : nil
            ]
        case .checkInEligible, .checkInModifiable, .dayOfArrival:
            [
                [.eligible, .checkedInMobile].contains(trip.stay.checkInStatus) ? .checkIn : nil,
                trip.services.isChatEnabled ? .message : nil,
                trip.reservation.isModifiable ? .modifyReservation : nil,
                trip.showAwardUpgradeEntry ? .requestUpgrade : nil
            ]
        case .inStay:
            [
                trip.showAwardUpgradeEntry ? .requestUpgrade : nil,
                .tripDetails,
                trip.stay.mobileKeyService.keyStatus == .ready ? .unlockDoor : nil,
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                trip.property.phoneNumber != nil ? .callUs : nil,
//                .share
            ]
        case .checkOutEligible:
            [
                .tripDetails,
                trip.stay.mobileKeyService.keyStatus == .ready ? .unlockDoor : nil,
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                .checkOut,
                trip.property.phoneNumber != nil ? .callUs : nil,
//                .share
            ]
        case .checkedOut:
            [
                .tripDetails,
                trip.services.isEnabled ? .requestServices : nil,
                trip.services.isChatEnabled ? .message : nil,
                !trip.property.formattedAddress.isEmpty ? .getDirections : nil,
                trip.property.phoneNumber != nil ? .callUs : nil,
//                .share
            ]
        case .unknown:
            []
        case .past:
            [
                .hotelBill,
                .rebook
            ]
        case .cancelled:
            []
        }

        return actions.compactMap { $0 }
    }
}


