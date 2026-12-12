//
//  TripCardLayoutTests.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 9/16/25.
//

import Testing
import Foundation
import SwiftUI
import Common
import CommonData
import CommonUI
@testable import MarriottTrips

@Suite("TripCardLayoutTests")
@MainActor
struct TripCardLayoutTests {

    private static func createMinimalTrip(
        arrivalDaysFromToday: Int,
        departureDaysFromToday: Int,
        orderStatus: OrderStatus = .active
    ) -> Trip {
        let today = LocalDate.today()
        let trip = Trip(
            id: UUID().uuidString,
            itemId: UUID().uuidString,
            confirmationNumber: "ABC123",
            cancellationNumber: nil,
            arrivalDate: today.adding(days: arrivalDaysFromToday),
            departureDate: today.adding(days: departureDaysFromToday)
        )
        trip.orderStatus = orderStatus

        // Base property
//        trip.property.name = "Test Hotel"
//        trip.property.brand = Property.Brand(id: "MC", code: "MC", name: "Marriott")
        trip.services.isChatEnabled = false
        trip.stay.checkInStatus = .none
        trip.stay.checkOutStatus = .none
        trip.services.isEnabled = false
        trip.awards.isEligible = false
        trip.reservation.isModifiable = false

        return trip
    }

    @Test("Future phase")
    func testLayoutForFuturePhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 60,
            departureDaysFromToday: 63
        )

        #expect(trip.phase == .future)

        // Test sections - no quick actions by default
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary
        ])

        // Test layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // No actions
        trip.reservation.isModifiable = false
        trip.awards.isEligible = false
        #expect(trip.phase == .future)
        #expect(trip.cardLayout.availableQuickActions == [])

        // Add modify reservation
        trip.reservation.isModifiable = true
        #expect(trip.phase == .future)
        #expect(trip.cardLayout.availableQuickActions == [.modifyReservation])

        // Add request upgrade
        trip.awards.isEligible = true
        #expect(trip.phase == .future)
        #expect(trip.cardLayout.availableQuickActions == [.modifyReservation, .requestUpgrade])
    }
    
    @Test("Prearrival phase")
    func testLayoutForPreArrivalPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 3,
            departureDaysFromToday: 6
        )

        #expect(trip.phase == .preArrival)

        // Sections
        #expect(trip.cardLayout.sections == [.hero, .tripSummary])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // No Actions
        trip.reservation.isModifiable = false
        trip.awards.isEligible = false
        #expect(trip.phase == .preArrival)
        #expect(trip.cardLayout.availableQuickActions == [])

        // Add modify reservations
        trip.reservation.isModifiable = true
        trip.awards.isEligible = false
        #expect(trip.phase == .preArrival)
        #expect(trip.cardLayout.availableQuickActions == [.modifyReservation])

        // Add request upgrade
        trip.reservation.isModifiable = true
        trip.awards.isEligible = true
        #expect(trip.phase == .preArrival)
        #expect(trip.cardLayout.availableQuickActions == [.modifyReservation, .requestUpgrade])
    }

    @Test("Check-in eligible phase")
    func testLayoutForCheckInEligiblePhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 1,
            departureDaysFromToday: 4
        )
        trip.stay.checkInStatus = .eligible

        #expect(trip.phase == .checkInEligible)

        // Sections
        #expect(trip.cardLayout.sections == [.hero, .tripSummary, .quickActions])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case
        trip.reservation.isModifiable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .checkInEligible)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .checkInEligible)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message])

        // Add modify reservation
        trip.reservation.isModifiable = true
        trip.awards.isEligible = false
        #expect(trip.phase == .checkInEligible)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation])

        // Add request upgrade
        trip.reservation.isModifiable = true
        trip.awards.isEligible = true
        #expect(trip.phase == .checkInEligible)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation, .requestUpgrade])
    }

    @Test("Check-in modifiable phase")
    func testLayoutForCheckInModifiablePhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 1,
            departureDaysFromToday: 4
        )
        trip.stay.checkInStatus = .checkedInMobile

        #expect(trip.phase == .checkInModifiable)

        // Sections
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case
        trip.reservation.isModifiable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .checkInModifiable)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .checkInModifiable)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message])

        // Add modify reservation
        trip.reservation.isModifiable = true
        #expect(trip.phase == .checkInModifiable)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation])

        // Add request upgrade
        trip.awards.isEligible = true
        #expect(trip.phase == .checkInModifiable)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation, .requestUpgrade])
    }

    @Test("Day of arrival phase")
    func testLayoutForDayOfArrivalPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 0,
            departureDaysFromToday: 3
        )
        trip.stay.checkInStatus = .checkedInMobile

        #expect(trip.phase == .dayOfArrival)

        // CheckInEligible status (not checked in yet)
        trip.stay.checkInStatus = .eligible
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // CheckedInMobile status
        trip.stay.checkInStatus = .checkedInMobile
        #expect(trip.phase == .dayOfArrival)

        // Without room number
        trip.stay.rooms = []
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case
        trip.reservation.isModifiable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message])

        // Add modify reservation
        trip.reservation.isModifiable = true
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation])

        // Add request upgrade
        trip.awards.isEligible = true
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.availableQuickActions == [.checkIn, .message, .modifyReservation, .requestUpgrade])

        // Sections - includes room numbers if available
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.phase == .dayOfArrival)
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .standard)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)
    }

    @Test("In-stay phase")
    func testLayoutForInStayPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -1,
            departureDaysFromToday: 2
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.rooms = [Stay.AssignedRoom(number: "2048", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .inStay)

        // Without room number
        trip.stay.rooms = []
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.sections == [
            .hero,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .detailed)
        #expect(trip.cardLayout.quickActionsLayout == .grid)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case (no phone, no address)
        trip.stay.mobileKeyService.keyStatus = .none //.init(code: .none)
        trip.services.isEnabled = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .share])

        // Add unlock door
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        trip.stay.mobileKeyService.keyStatus = .ready //.init(code: .ready)
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .share])

        // Add request services
        trip.services.isEnabled = true
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .share])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .message, .share])

        // Add get directions and call us (MockProperty has both address and phone)
        trip.property.data = MockProperty.sheratonGrandLA
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .message, .getDirections, .callUs, .share])

        // Sections - includes room numbers if available
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.phase == .inStay)
        #expect(trip.cardLayout.sections == [
            .hero,
            .roomNumbers,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .detailed)
        #expect(trip.cardLayout.quickActionsLayout == .grid)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)
    }

    @Test("Check-out eligible phase")
    func testLayoutForCheckOutEligiblePhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -2,
            departureDaysFromToday: 0
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.checkOutStatus = .eligible
        trip.stay.rooms = [Stay.AssignedRoom(number: "3072", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .checkOutEligible)

        // Without room number
        trip.stay.rooms = []
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.sections == [
            .hero,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .detailed)
        #expect(trip.cardLayout.quickActionsLayout == .grid)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case (no phone, no address)
        trip.stay.mobileKeyService.keyStatus = .none //.init(code: .none)
        trip.services.isEnabled = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .checkOut, .share])

        // Add unlock door
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        trip.stay.mobileKeyService.keyStatus = .ready
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .checkOut, .share])

        // Add request services
        trip.services.isEnabled = true
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .checkOut, .share])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .message, .checkOut, .share])

        // Add get directions and call us
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .unlockDoor, .requestServices, .message, .getDirections, .checkOut, .callUs, .share])

        // Sections - includes room numbers if available
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.phase == .checkOutEligible)
        #expect(trip.cardLayout.sections == [
            .hero,
            .roomNumbers,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .detailed)
        #expect(trip.cardLayout.quickActionsLayout == .grid)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)
    }

    @Test("Checked-out phase")
    func testLayoutForCheckedOutPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -2,
            departureDaysFromToday: 0
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.checkOutStatus = .checkedOut
        trip.stay.rooms = [Stay.AssignedRoom(number: "512", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .checkedOut)

        // Sections - includes room numbers if available
        #expect(trip.cardLayout.sections == [
            .hero,
            .roomNumbers,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .detailed)
        #expect(trip.cardLayout.quickActionsLayout == .grid)
        #expect(trip.cardLayout.overlayButton == .notifications)
//        #expect(trip.cardLayout.statusBadgeText != nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)

        // Quick actions
        // Base case (no phone, no address)
        trip.services.isEnabled = false
        trip.services.isChatEnabled = false
        #expect(trip.phase == .checkedOut)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .share])

        // Add request services
        trip.services.isEnabled = true
        #expect(trip.phase == .checkedOut)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .requestServices, .share])

        // Add message
        trip.services.isChatEnabled = true
        #expect(trip.phase == .checkedOut)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .requestServices, .message, .share])

        // Add get directions
        // Add get directions and call us
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        #expect(trip.phase == .checkedOut)
        #expect(trip.cardLayout.availableQuickActions == [.tripDetails, .requestServices, .message, .getDirections, .callUs, .share])
    }

    @Test("Past phase")
    func testLayoutForPastPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -60,
            departureDaysFromToday: -57
        )
        trip.orderStatus = .fulfilled

        #expect(trip.phase == .past)

        // Sections
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary,
            .quickActions
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .compact)
        #expect(trip.cardLayout.quickActionsLayout == .list)
        #expect(trip.cardLayout.overlayButton == .favorite)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(!trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(!trip.cardLayout.isConfirmationNumberLabelVisible)

        // Test available quick actions - only hotelBill and rebook are possible
        #expect(trip.cardLayout.availableQuickActions == [.hotelBill, .rebook])
    }

    @Test("Cancelled phase")
    func testLayoutForCancelledPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 30,
            departureDaysFromToday: 33
        )
        trip.orderStatus = .cancelled
        trip.cancellationNumber = "1234567"

        #expect(trip.phase == .cancelled)

        // Sections
        #expect(trip.cardLayout.sections == [
            .tripSummary
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .none)
        #expect(trip.cardLayout.quickActionsLayout == .none)
        #expect(trip.cardLayout.overlayButton == .none)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isCancellationNumberLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)
        #expect(!trip.cardLayout.isPointsEarnedLabelVisible)
        #expect(!trip.cardLayout.isRoomDescriptionLabelVisible)

        // Quick Actions
        #expect(trip.cardLayout.availableQuickActions == [])
    }

    @Test("Unknown phase")
    func testLayoutForUnknownPhase() {
        let trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 10,
            departureDaysFromToday: 13
        )
        trip.stay.checkInStatus = .checkedInHouse
        trip.stay.checkOutStatus = .none
        trip.orderStatus = .active

        #expect(trip.phase == .unknown)

        // Sections
        #expect(trip.cardLayout.sections == [
            .hero,
            .tripSummary
        ])

        // Layout properties
        #expect(trip.cardLayout.heroLayout == .compact)
        #expect(trip.cardLayout.quickActionsLayout == .none)
        #expect(trip.cardLayout.overlayButton == .none)
//        #expect(trip.cardLayout.statusBadgeText == nil)
        #expect(trip.cardLayout.isRoomDescriptionLabelVisible)
        #expect(trip.cardLayout.isConfirmationNumberLabelVisible)
        #expect(trip.cardLayout.isCancellationNumberLabelVisible)

        // Quick actions
        #expect(trip.cardLayout.availableQuickActions == [])
    }

}

// MARK: - Property Extension for Testing

extension Property {
    /// Helper computed property matching what's used in the views
    var formattedAddress: String {
        guard let line1 = address.line1, !line1.isEmpty else { return "" }
        var components = [line1]
        if let city = address.city {
            components.append(city)
        }
        if let state = address.stateProvince?.code {
            components.append(state)
        }
        return components.joined(separator: ", ")
    }
}
