//
//  TripsLandingPageTripsCardsTests.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 9/29/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class TripsLandingPageTripsCardsTests: TripsBaseTest {

    func testTripCards() throws {
        
        try skipFlakyTest("Not passing consistently possibly due to mocks")
        
        /// Quick Actions for “In-Stay”, “Check out eligible”, and “Check out modifiable” status - https://marriottcloud.atlassian.net/browse/GTI-2818
        // Scenario 1 : Add Quick Actions for “In-Stay”, “Check out eligible”, and “Check out modifiable” status
        // GIVEN users land on the ”Trips” tab - Current page

        let currentTrips = tripsPage.selectCurrentTrips()

        // WHEN there is a “Check Out Eligible“ or “In Stay” or “Check out modifiable” trip card in the list
        // Check Out Eligible
        let checkoutEligible = currentTrips.viewTripCard(
            for: checkoutPropertyText
        )
        try checkoutEligible.isCheckoutEligibleCardShowing()
            .verifyCardText(
                for: .statusBadgeText,
                with: checkoutStatusBadgeText
            )
            .verifyCardText(
                for: .brandLogoImage,
                with: checkoutBrandLogoImage
            )
            .verifyCardText(
                for: .propertyName,
                with: checkoutPropertyText
            )
            .verifyCardText(for: .stayDurationText, with: checkoutStayDate)

            // THEN app should display following CTAs, ordered by priority (See Image Attachment) “Trip Details”, “Mobile Key”/”Unlock Door”, “Service Request”, “Message”, “Get Direction”, “Check out”, “Call”, and “Share”
            .verifyQuickActionOrder([
                .tripDetailsButton, .requestServicesButton, .messageButton,
            ])
            .verifyQuickActionOrder([
                .getDirectionsButton, .checkOutButton, .callUsButton,
            ])
            .verifyCardText(
                for: .tripDetailsButtonIcon,
                with: tripDetailsButtonIcon
            )
            .verifyCardText(
                for: .tripDetailsButtonTitle,
                with: tripDetailsButtonTitle
            )
            .verifyCardText(
                for: .requestServicesIcon,
                with: requestServicesIcon
            )
            .verifyCardText(
                for: .requestServicesTitle,
                with: requestServicesTitle
            )
            .verifyCardText(
                for: .messageIcon,
                with: messageIcon
            )
            .verifyCardText(
                for: .messageTitle,
                with: messageTitle
            )
            .verifyCardText(
                for: .getDirectionsButtonIcon,
                with: getDirectionsButtonIcon
            )
            .verifyCardText(
                for: .getDirectionsButtonTitle,
                with: getDirectionsButtonTitle
            )
            .verifyCardText(
                for: .checkOutButtonIcon,
                with: checkOutButtonIcon
            )
            .verifyCardText(
                for: .checkOutButtonTitle,
                with: checkOutButtonTitle
            )
            .verifyCardText(
                for: .callUsButtonIcon,
                with: callUsButtonIcon
            )
            .verifyCardText(
                for: .callUsButtonTitle,
                with: callUsButtonTitle
            )

        /// Redesign Trips Card-"In Stay"& "Check out Eligible"& "Check out Modifiable" - https://marriottcloud.atlassian.net/browse/GTI-2917
        // Scenario 1: Redesign the “In-Stay” , “Check out Eligible”, and “Check out modifiable” trips card
        // GIVEN users land on the “Trips” tab - Current page
        // WHEN there is a “in-stay” , “check out eligible” and “check out modifiable” trip in the list
        // In-Stay
        let inStay = currentTrips.viewTripCard(for: inStayPropertyText)

        // THEN display:
        /* resized hotel image (NEW) - UI detail reference to Figma design
        in-stay tag (NEW)
        brand logo move to right corner of image (NEW)
        hotel name (as-is),
        check in and check out date (as-is),
        stay period (NEW)
        room type (NEW)
        quick action CTAs (NEW)
        room number (as-is)
        hide room number CTA (as-is)
        AND remove the confirmation number
         */
        try inStay.isInStayCardShowing()
            .verifyCardText(for: .statusBadgeText, with: inStayStatusBadgeText)
            .verifyCardText(for: .brandLogoImage, with: inStayBrandLogoImage)
            .verifyCardText(for: .propertyName, with: inStayPropertyText)
            .verifyCardText(for: .stayDurationText, with: inStayDate)
            .verifyQuickActionOrder([
                .tripDetailsButton, .requestServicesButton, .messageButton,
            ])
            .verifyCardText(
                for: .tripDetailsButtonIcon,
                with: tripDetailsButtonIcon
            )
            .verifyCardText(
                for: .tripDetailsButtonTitle,
                with: tripDetailsButtonTitle
            )
            .verifyCardText(
                for: .requestServicesIcon,
                with: requestServicesIcon
            )
            .verifyCardText(
                for: .requestServicesTitle,
                with: requestServicesTitle
            )
            .verifyCardText(
                for: .messageIcon,
                with: messageIcon
            )
            .verifyCardText(
                for: .messageTitle,
                with: messageTitle
            )
            .verifyCardText(for: .shareButtonIcon, with: shareButtonIcon)
            .verifyCardText(for: .shareButtonTitle, with: shareButtonTitle)

        // Scenario 2: CTA Model
        // GIVEN not all hotels enable all actions (e.g., some hotels may not support "Message", “Service Request”, or "Mobile Key")
        // THEN display the CTA by priority (max.6, min. 4)
        // TODO: Need to check after mocking Trip Details

        /// When a user has an upcoming reservation which is check-in eligible/check-in modifiable and lands on the Current Trips Tab then they will see redesigned trips card for "Check In Eligible" - https://marriottcloud.atlassian.net/browse/GTI-2595

        // GIVEN: User has an upcoming reservation which is check-in eligible/check-in modifiable
        // WHEN: User lands on the Current Trips tab
        let checkInEligible = currentTrips.viewTripCard(
            for: checkInEligiblePropertyText
        )

        // THEN: User will see redesigned Trips Card for "Check In Eligible" (see notes for details)
        try checkInEligible.isCheckInEligibleShowing()
//            .verifyCardText(
//                for: .statusBadgeText,
//                with: checkInEligibleStatusBadgeText
//            )
            .verifyCardText(
                for: .brandLogoImage,
                with: checkInEligibleBrandLogoImage
            )
            .verifyCardText(
                for: .propertyName,
                with: checkInEligiblePropertyText
            )
            .verifyCardText(for: .stayDurationText, with: checkInEligibleDate)
            .verifyQuickActionOrder([.checkInButton, .modifyReservationButton])
            .verifyCardText(for: .checkInButtonIcon, with: checkInButtonIcon)
            .verifyCardText(for: .checkInButtonTitle, with: checkInButtonTitle)

        // WHEN: User clicks “Check In“
        // THEN: User is navigated to “Mobile Check in” page
        // TODO: Need to implement

        // WHEN: User clicks on “Message“
        // THEN: User is navigated to “Chat” page
        // TODO: Need to implement

        // WHEN: Reservation is modifiable
        // THEN: User will see “Modify Reservation” CTA on the card
        // TODO: Need to implement

        // WHEN: The user clicks the “Modify Reservation”
        // THEN: User will be navigated to reservation detail page
        // TODO: Need to implement

        // WHEN: User has nightly upgrade awards in their account
        // THEN: User will see “Request Upgrade” CTA
        // TODO: Need to implement

        // WHEN: User clicks the “Request Upgrade”
        // THEN: User is navigated to request nightly upgrade awards page (remaining as-is)
        // TODO: Need to implement

        /// When a user has an upcoming reservation and lands on the Current Trips Tab then they will see redesigned trips card for pre-arrival - https://marriottcloud.atlassian.net/browse/GTI-2594
        // GIVEN: User has an upcoming reservation
        // WHEN: User lands on the Current Trips tab
        let preArrival = currentTrips.viewTripCard(for: preArrivalPropertyText)

        // THEN: User will see redesigned Trips Card for Pre-Arrival (see notes for details)
        try preArrival.isPreArrivalShowing()
            .verifyCardText(
                for: .statusBadgeText,
                with: preArrivalStatusBadgeText
            )
            .verifyCardText(
                for: .brandLogoImage,
                with: preArrivalBrandLogoImage
            )
            .verifyCardText(for: .propertyName, with: preArrivalPropertyText)
            .verifyCardText(for: .stayDurationText, with: preArrivalDate)
            .verifyCardText(
                for: .confirmationNumberLabel,
                with: confirmationNumberLabel
            )
            .verifyQuickActionOrder([.modifyReservationButton])

            // WHEN: Reservation is modifiable
            // THEN: User will see “Modify Reservation” CTA on the card
            .verifyCardText(
                for: .modifyReservationButtonIcon,
                with: modifyReservationButtonIcon
            )
            .verifyCardText(
                for: .modifyReservationButtonTitle,
                with: modifyReservationButtonTitle
            )

        // WHEN: The user clicks the “Modify Reservation”
        // THEN: User will be navigated to reservation detail page
        // TODO: Need to implement

        // WHEN: User has nightly upgrade awards in their account
        // THEN: User will see “Request Upgrade” CTA
        // TODO: Need to implement

        // WHEN: User clicks the “Request Upgrade”
        // THEN: User is navigated to request nightly upgrade awards page (remaining as-is)
        // TODO: Need to implement

    }

    func testPastTrips() throws {
        /// Trips Landing Page- Redesign Trips Card- "Past" - https://marriottcloud.atlassian.net/browse/GTI-2893
        try mockHelper.registerMock(
            data: MockTripsData.mockDragonTripData(
                orderScenario: CommerceOrderScenario.pastReservation()
            ),
            for: "DragonBasicTrips"
        )

        // Scenario 1 : Add Quick Actions for ”Past”
        // GIVEN users land on the “Trips” tab - Past page
        let pastTrips = tripsPage.selectPastTrips()

            // WHEN there is a “Past” trip in the list
            .viewTripCard(for: inStayPropertyText)
        try pastTrips.isPastTripCardShowing()
            .verifyCardText(for: .statusBadgeText, with: pastStatusBadgeText)
            .verifyCardText(for: .brandLogoImage, with: inStayBrandLogoImage)
            .verifyCardText(for: .propertyName, with: inStayPropertyText)

            // THEN display “Hotel Bills“, “Rebook” CTAs
            .verifyCardText(
                for: .hotelBillButtonTitle,
                with: hotelBillButtonTitle
            )
            .verifyCardText(for: .rebookButtonTitle, with: rebookButtonTitle)
            .verifyQuickActionOrder([
                .hotelBillButton, .rebookButton,
            ])

            // WHEN the user clicks “Hotel Bills“
            .viewHotelBill()

            // THEN navigate to “Hotel Bill” page
            .assertIsShowing()
            .navigateBack()

            // WHEN the user clicks “Rebook“
            // THEN navigate to “Date Selection” page
            // TODO: Need to implement

            // Scenario 2: Add Stay Period
            // GIVEN users land on the ”Trips” tab - Past page
            // WHEN there is a “Past” trip in the list
            // THEN display stay period next to date
            .verifyCardText(for: .stayDurationText, with: pastStayDate)

    }

    func testCancelledTrips() throws {
        /// As a user, if I cancelled a trip, I’d like to confirm the cancellation, as well as have the option to remake the booking for the same hotel.  If choosing to rebook I would like to take to more details about that property. - https://marriottcloud.atlassian.net/browse/GTI-2584
        try mockHelper.registerMock(
            data: MockTripsData.mockDragonTripData(
                orderScenario: CommerceOrderScenario.cancelledReservation()
            ),
            for: "DragonBasicTrips"
        )

        // Test Case Scenario
        // GIVEN: User had a reservation which is now canceled and shows up in the Canceled Trips Page
        let canceledTrips = tripsPage.selectCanceledTrips()

            // WHEN: User lands on the Canceled Trips Page
            .viewTripCard(for: cancelledPropertyText)

        // THEN: User will see details about the canceled reservation in the following format (in notes)
        try canceledTrips.isCancelledTripCardShowing()
            .verifyCardText(for: .propertyName, with: cancelledPropertyText)
            .verifyCardText(for: .stayDurationText, with: cancelledStayDate)
            .verifyCardText(
                for: .confirmationNumberLabel,
                with: cancelledConfirmationNumberLabel
            )

        // WHEN: User taps on the card
        // THEN: User will be taken to Hotel Details Page of the same property reservation that was canceled
        // TODO: Need to implement
    }
}
