//
//  TripDetailsLayoutTests.swift
//  MarriottTripsTests
//
//  Created by Paul Kim on 9/19/25.
//

import Testing
import Foundation
import SwiftUI
import Common
import CommonData
import CommonUI
@testable import MarriottTrips

@Suite("TripDetailsLayoutTests")
@MainActor
struct TripDetailsLayoutTests {

    private static func createMinimalTrip(
        arrivalDaysFromToday: Int,
        departureDaysFromToday: Int,
        orderStatus: OrderStatus = .active
    ) -> Trip {
        let today = LocalDate.today()
        var trip = Trip(
            id: UUID().uuidString,
            itemId: UUID().uuidString,
            confirmationNumber: "ABC123",
            cancellationNumber: nil,
            arrivalDate: today.adding(days: arrivalDaysFromToday),
            departureDate: today.adding(days: departureDaysFromToday)
        )
        trip.orderStatus = orderStatus

        // Base property
        trip.services.isChatEnabled = false
        trip.stay.checkInStatus = .none
        trip.stay.checkOutStatus = .none
        trip.services.isEnabled = false
        trip.awards.isEligible = false
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false

        return trip
    }

    @Test("Future phase")
    func testLayoutForFuturePhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 60,
            departureDaysFromToday: 63
        )
        #expect(trip.phase == .future)

        // Base: no phone, no address, no amenities
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false

        
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add NUA eligibility
        trip.awards.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "555-1234"
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .callUs,
            .addToCalendar,
            .getDirections,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .callUs,
            .addToCalendar,
            .getDirections,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .callUs,
            .addToCalendar,
            .getDirections,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Pre-arrival phase")
    func testLayoutForPreArrivalPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 3,
            departureDaysFromToday: 6
        )

        #expect(trip.phase == .preArrival)

        // Base property
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false

        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add NUA eligibility
        trip.awards.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .addToCalendar,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "555-1234"
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .callUs,
            .addToCalendar,
            .getDirections,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .lookingForward)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .callUs,
            .addToCalendar,
            .getDirections,
            .reserveAnUberRide,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurant
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Check-in eligible phase")
    func testLayoutForCheckInEligiblePhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 1,
            departureDaysFromToday: 4
        )
        trip.stay.checkInStatus = .eligible

        #expect(trip.phase == .checkInEligible)

        // Base property
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false

        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "555-1234"
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add NUA eligibility
        trip.awards.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .timeToCheckIn)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Check-in modifiable phase")
    func testLayoutForCheckInModifiablePhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 1,
            departureDaysFromToday: 4
        )
        trip.stay.checkInStatus = .checkedInMobile

        #expect(trip.phase == .checkInModifiable)

        // Base property
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false

        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "+1-234-567-8900"
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add NUA eligibility
        trip.awards.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .reserveAnUberRide,
            .addToCalendar,
            .addToWishlist,
            .share
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.requestUpgrade, .modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Day of arrival phase")
    func testLayoutForDayOfArrivalPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 0,
            departureDaysFromToday: 3
        )
        trip.stay.checkInStatus = .checkedInMobile

        #expect(trip.phase == .dayOfArrival)

        // Base property
        trip.stay.rooms = []
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false
        trip.stay.mobileKeyService.keyStatus = .none
        trip.stay.mobileKeyService.isEligible = false
        trip.stay.isMobileDiningEnabled = false

        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add room number
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "+1-234-567-8900"
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile key eligible
        trip.stay.mobileKeyService.keyStatus = .eligible
        trip.stay.mobileKeyService.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .requestMobileKey,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Change to mobile key ready
        trip.stay.mobileKeyService.keyStatus = .ready
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile dining
        trip.stay.isMobileDiningEnabled = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .orderFood,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .orderFood,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add NUA eligibility (not available during day of arrival)
        trip.awards.isEligible = true
        #expect(trip.detailsLayout.stayMessage == .seeYouSoon)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .orderFood,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("In-stay phase")
    func testLayoutForInStayPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -1,
            departureDaysFromToday: 2
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.rooms = [Stay.AssignedRoom(number: "2048", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .inStay)

        // Base property
        trip.stay.rooms = []
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false
        trip.stay.mobileKeyService.keyStatus = .none
        trip.stay.mobileKeyService.isEligible = false
        trip.stay.isMobileDiningEnabled = false

        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add room number
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "+1-234-567-8900"
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile key ready
        trip.stay.mobileKeyService.keyStatus = .ready
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile dining
        trip.stay.isMobileDiningEnabled = true
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .orderFood,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .enjoyYourStay)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .requestServices,
            .message,
            .orderFood,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Check-out eligible phase")
    func testLayoutForCheckOutEligiblePhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -2,
            departureDaysFromToday: 0
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.checkOutStatus = .eligible
        trip.stay.rooms = [Stay.AssignedRoom(number: "3072", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .checkOutEligible)

        // Base property
        trip.stay.rooms = []
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false
        trip.stay.mobileKeyService.keyStatus = .none
        trip.stay.mobileKeyService.isEligible = false
        trip.stay.isMobileDiningEnabled = false

        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add room number
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "+1-234-567-8900"
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile key ready
        trip.stay.mobileKeyService.keyStatus = .ready
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile dining
        trip.stay.isMobileDiningEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .message,
            .orderFood,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add modifiable reservation
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .checkInOutButton,
            .dates,
            .roomNumbers,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .message,
            .orderFood,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [.modifyOrCancelReservation])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Checked-out phase")
    func testLayoutForCheckedOutPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -2,
            departureDaysFromToday: 0
        )
        trip.stay.checkInStatus = .checkedInMobile
        trip.stay.checkOutStatus = .checkedOut
        trip.stay.rooms = [Stay.AssignedRoom(number: "512", friendlyRoomName: nil, directions: nil, isPrimary: true)]

        #expect(trip.phase == .checkedOut)

        // Base property
        trip.stay.rooms = []
        // Base: no phone, no address
        
        trip.reservation.isModifiable = false
        trip.reservation.isCancellable = false
        trip.awards.isEligible = false
        trip.services.isChatEnabled = false
        trip.services.isEnabled = false
        trip.stay.mobileKeyService.keyStatus = .none
        trip.stay.mobileKeyService.isEligible = false
        trip.stay.isMobileDiningEnabled = false

        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add address
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.address.line1 = "123 Main St"
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add phone number
        trip.property.data = MockProperty.Builder.testWithPhoneAndAddress()
        // trip.property.phoneNumber = "+1-234-567-8900"
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile key ready
        trip.stay.mobileKeyService.keyStatus = .ready
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add services
        trip.services.isEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile chat
        trip.services.isChatEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .message,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add mobile dining
        trip.stay.isMobileDiningEnabled = true
        #expect(trip.detailsLayout.stayMessage == .weMissYou)
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .hotel, .reservation, .offer])
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates,
            .quickActions
        ])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])
        #expect(trip.detailsLayout.availableQuickActions == [
            .unlockDoor,
            .reserveAnUberRide,
            .requestServices,
            .message,
            .orderFood,
            .getDirections,
            .callUs,
            .addToWishlist,
            .share,
            .addToCalendar
        ])
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Note: No reservation modifications allowed for checked out phase
        trip.reservation.isModifiable = true
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Past phase")
    func testLayoutForPastPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: -60,
            departureDaysFromToday: -57
        )
        trip.orderStatus = .fulfilled

        #expect(trip.phase == .past)

        // Test welcome message
        #expect(trip.detailsLayout.stayMessage == .weMissYou)

        // Test stay section items - only dates
        #expect(trip.detailsLayout.staySectionItems == [
            .message,
            .dates
        ])

        // Test available quick actions - none for past
        #expect(trip.detailsLayout.availableQuickActions == [])

        // Test screen sections
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])

        // Test hotel section items - linkList for past phase
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])

        // Test hotel link list items
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])

        // Test available activities - none by default
        #expect(trip.detailsLayout.availableActivities == [])

        // No reservation link list items for past
        #expect(trip.detailsLayout.reservationLinkListItems == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

    @Test("Cancelled phase")
    func testLayoutForCancelledPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 30,
            departureDaysFromToday: 33
        )
        trip.orderStatus = .cancelled
        trip.reservation.cancellationNumber = "1234567"

        #expect(trip.phase == .cancelled)

        // Test welcome message - nil for cancelled
        #expect(trip.detailsLayout.stayMessage == nil)

        // Test stay section items - only dates
        #expect(trip.detailsLayout.staySectionItems == [
            .dates
        ])

        // Test screen sections
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])

        // Test hotel section items - can still show dining/activities but no link list
        // trip.property.restaurants = []
        #expect(trip.detailsLayout.hotelSectionItems == [.dining])

        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining])
        #expect(trip.detailsLayout.availableActivities == [])

        // Test hotel link list items - still returns values but not shown in UI for cancelled
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])

        // Test available quick actions - none for cancelled
        #expect(trip.detailsLayout.availableQuickActions == [])

        // No reservation link list items for cancelled
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities - note: Cancelled phase doesn't show linkList
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities])

        // Remove restaurants
        // trip.property.restaurants = []
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities])
    }

    @Test("Unknown phase")
    func testLayoutForUnknownPhase() {
        var trip = Self.createMinimalTrip(
            arrivalDaysFromToday: 10,
            departureDaysFromToday: 13
        )
        trip.stay.checkInStatus = .checkedInHouse
        trip.stay.checkOutStatus = .none
        trip.orderStatus = .active

        #expect(trip.phase == .unknown)

        // Test welcome message - nil for unknown
        #expect(trip.detailsLayout.stayMessage == nil)

        // Without room - should show check-in button
        trip.stay.rooms = []
        #expect(trip.detailsLayout.staySectionItems == [
            .checkInOutButton,
            .dates
        ])

        // Test screen sections
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])

        // Test hotel section items
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])

        // Test hotel link list items
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])

        // Test available activities
        #expect(trip.detailsLayout.availableActivities == [])

        // With room - should show room numbers
        trip.stay.rooms = [Stay.AssignedRoom(number: "101", friendlyRoomName: nil, directions: nil, isPrimary: true)]
        #expect(trip.detailsLayout.staySectionItems == [
            .dates,
            .roomNumbers
        ])

        // Test screen sections - same after room mutation
        #expect(trip.detailsLayout.sections == [.stay, .loyalty, .reservation, .hotel, .offer])

        // Test hotel section items - same after room mutation
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .linkList])

        // Test hotel link list items - same after room mutation
        #expect(trip.detailsLayout.hotelLinkListItems == [.hotelDetails, .parkingAndTransit, .planYourStay])

        // Test available activities - same after room mutation
        #expect(trip.detailsLayout.availableActivities == [])

        // Test available quick actions - none for unknown
        #expect(trip.detailsLayout.availableQuickActions == [])

        // No reservation link list items for unknown
        #expect(trip.detailsLayout.reservationLinkListItems == [])
        #expect(trip.detailsLayout.availableActivities == [])

        // Add activities
        // trip.property.hasSpa = true
        trip.property.data = MockProperty.Builder.testWithSpa()
        #expect(trip.detailsLayout.availableActivities == [.spa])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasGolf = true
        trip.property.data = MockProperty.Builder.testWithSpaAndGolf()
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // trip.property.hasFitness = true
        trip.property.data = MockProperty.Builder.testWithAllAmenities()
        // trip.property.hasAttractions = true
        #expect(trip.detailsLayout.availableActivities == [.spa, .golf, .fitness, .attractions])
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])

        // Add restaurants
        // trip.property.restaurants = [Property.Restaurant(id: "1", name: "Test Restaurant", onProperty: true)]
        #expect(trip.detailsLayout.hotelSectionItems == [.dining, .activities, .linkList])
    }

}
