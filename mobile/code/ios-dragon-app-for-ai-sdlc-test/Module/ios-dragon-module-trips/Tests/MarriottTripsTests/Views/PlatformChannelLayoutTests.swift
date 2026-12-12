//
//  PlatformChannelLayoutTests.swift
//  MarriottTripsTests
//

import Testing
import Foundation
import Common
import CommonData
import CommonUI
@testable import MarriottTrips

@Suite("PlatformChannelLayoutTests")
@MainActor
struct PlatformChannelLayoutTests {

    private static func makeEligibleFutureTrip(creator: Reservation.Creator = .unknown) -> Trip {
        let today = LocalDate.today()
        let trip = Trip(
            id: UUID().uuidString,
            itemId: UUID().uuidString,
            confirmationNumber: "ABC123",
            cancellationNumber: nil,
            arrivalDate: today.adding(days: 60),
            departureDate: today.adding(days: 63)
        )
        trip.orderStatus = .active
        trip.stay.checkInStatus = .none
        trip.stay.checkOutStatus = .none
        trip.awards.isEligible = true
        trip.awards.options = [AwardOption(id: "exec", images: [])]
        trip.awards.request = nil
        trip.numberOfRooms = 1
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.reservation.creator = creator
        return trip
    }

    @Test("App eligible shows NUA entry and actions modify section")
    func appEligibleShowsAwardUpgradeEntry() {
        let trip = Self.makeEligibleFutureTrip()
        let layout = trip.reservationDetailsLayout

        #expect(trip.phase == .future)
        #expect(trip.showAwardUpgradeEntry)
        #expect(trip.cardLayout.availableQuickActions.contains(.requestUpgrade))
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.requestUpgrade))
        #expect(layout.modifySectionMode == .actions)
        #expect(layout.channelSourceLabel == nil)
        #expect(layout.sections.contains(.payment))
        #expect(layout.roomLinkListItems.contains(.awards))
        #expect(trip.suiteUpgradeNotification == .eligible)
    }

    @Test("WMP hides NUA and uses platform notice")
    func wmpHidesAwardUpgradeAndShowsPlatformNotice() {
        let trip = Self.makeEligibleFutureTrip(creator: .wmp)
        let layout = trip.reservationDetailsLayout

        #expect(trip.phase == .future)
        #expect(trip.showAwardUpgradeEntry == false)
        #expect(trip.cardLayout.availableQuickActions.contains(.requestUpgrade) == false)
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.requestUpgrade) == false)
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.modifyOrCancelReservation))
        #expect(layout.modifySectionMode == .platformNotice)
        #expect(layout.sections.contains(.payment) == false)
        #expect(layout.channelSourceLabel?.key == LocalizedStringResource.ReservationDetails.reservationDetailChannelSourceWmp.key)
        #expect(layout.platformRestrictionText?.key == LocalizedStringResource.ReservationDetails.reservationDetailPlatformRestrictionWmp.key)
        #expect(trip.suiteUpgradeNotification == nil)
        #expect(layout.roomLinkListItems.contains(.awards) == false)

        trip.awards.request = AwardRequest(
            type: "SUITE_NIGHT_AWARD",
            status: .pending,
            options: []
        )
        #expect(trip.suiteUpgradeNotification == nil)
    }

    @Test("Fliggy hides NUA and uses Fliggy copy")
    func fliggyHidesAwardUpgradeAndShowsFliggyCopy() {
        let trip = Self.makeEligibleFutureTrip(creator: .fliggy)
        let layout = trip.reservationDetailsLayout

        #expect(trip.showAwardUpgradeEntry == false)
        #expect(trip.cardLayout.availableQuickActions.contains(.requestUpgrade) == false)
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.requestUpgrade) == false)
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.modifyOrCancelReservation))
        #expect(layout.modifySectionMode == .platformNotice)
        #expect(layout.sections.contains(.payment) == false)
        #expect(layout.channelSourceLabel?.key == LocalizedStringResource.ReservationDetails.reservationDetailChannelSourceFliggy.key)
        #expect(layout.platformRestrictionText?.key == LocalizedStringResource.ReservationDetails.reservationDetailPlatformRestrictionFliggy.key)
        #expect(trip.suiteUpgradeNotification == nil)
        #expect(layout.roomLinkListItems.contains(.awards) == false)
    }

    @Test("Alibaba uses Fliggy copy")
    func alibabaUsesFliggyCopy() {
        let trip = Self.makeEligibleFutureTrip(creator: .alibaba)
        let layout = trip.reservationDetailsLayout

        #expect(trip.showAwardUpgradeEntry == false)
        #expect(trip.detailsLayout.reservationLinkListItems.contains(.modifyOrCancelReservation))
        #expect(layout.modifySectionMode == .platformNotice)
        #expect(layout.sections.contains(.payment) == false)
        #expect(layout.channelSourceLabel?.key == LocalizedStringResource.ReservationDetails.reservationDetailChannelSourceFliggy.key)
        #expect(layout.platformRestrictionText?.key == LocalizedStringResource.ReservationDetails.reservationDetailPlatformRestrictionFliggy.key)
        #expect(trip.suiteUpgradeNotification == nil)
        #expect(layout.roomLinkListItems.contains(.awards) == false)
    }

    @Test("Free cancellation deadline text follows mapped date")
    func freeCancellationDeadlineTextFollowsMappedDate() {
        let trip = Self.makeEligibleFutureTrip(creator: .wmp)
        let layout = trip.reservationDetailsLayout

        #expect(layout.freeCancellationDeadlineText == nil)

        trip.room.termsAndConditions.freeCancellationUntil = Date(timeIntervalSince1970: 1_735_689_600)
        #expect(trip.reservationDetailsLayout.freeCancellationDeadlineText != nil)

        trip.room.termsAndConditions.freeCancellationUntil = nil
        #expect(trip.reservationDetailsLayout.freeCancellationDeadlineText == nil)
    }
}
