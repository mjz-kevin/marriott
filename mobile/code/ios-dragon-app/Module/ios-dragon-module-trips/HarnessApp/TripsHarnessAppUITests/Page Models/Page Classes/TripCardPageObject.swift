//
//  TripCardPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

enum TripCardElements: String, CaseIterable, ElementMappable {
    case tripCard
    case heroImage
    case statusBadgeText
    case favoriteOverlayButton
    case notificationsButton
    case brandLogoImage
    case roomDisplayText

    case propertyName
    case stayDurationText
    case pointsEarnedLabel

    case gridLayout
    case tripDetailsButton
    case tripDetailsButtonIcon = "tripDetailsButton.quickActionIcon"
    case tripDetailsButtonTitle = "tripDetailsButton.quickActionTitle"

    case requestServicesButton
    case requestServicesIcon = "requestServicesButton.quickActionIcon"
    case requestServicesTitle = "requestServicesButton.quickActionTitle"

    case messageButton
    case messageIcon = "messageButton.quickActionIcon"
    case messageTitle = "messageButton.quickActionTitle"

    case getDirectionsButton
    case getDirectionsButtonIcon = "getDirectionsButton.quickActionIcon"
    case getDirectionsButtonTitle = "getDirectionsButton.quickActionTitle"

    case checkOutButton
    case checkOutButtonIcon = "checkOutButton.quickActionIcon"
    case checkOutButtonTitle = "checkOutButton.quickActionTitle"

    case callUsButton
    case callUsButtonIcon = "callUsButton.quickActionIcon"
    case callUsButtonTitle = "callUsButton.quickActionTitle"

    case shareButton
    case shareButtonIcon = "shareButton.quickActionIcon"
    case shareButtonTitle = "shareButton.quickActionTitle"

    case listLayout
    case checkInButton
    case checkInButtonIcon = "checkInButton.listItemLeadingIcon"
    case checkInButtonTitle = "checkInButton.listItemTitle"

    case modifyReservationButton  // Temp workaround
    case modifyReservationButtonIcon =
        "listLayout.listItemLeadingIcon"
    case modifyReservationButtonTitle = "listLayout.listItemTitle"

    case hotelBillButton
    case hotelBillButtonIcon = "hotelBillButton.listItemLeadingIcon"
    case hotelBillButtonTitle = "hotelBillButton.listItemTitle"

    case rebookButton
    case rebookButtonIcon = "rebookButton.listItemLeadingIcon"
    case rebookButtonTitle = "rebookButton.listItemTitle"

    case confirmationNumberLabel

    var elementType: XCUIElement.ElementType {
        switch self {
        case .tripCard, .heroImage, .hotelBillButton, .rebookButton,
            .checkInButton, .modifyReservationButton, .gridLayout, .listLayout:
            return .other
        case .favoriteOverlayButton, .notificationsButton, .tripDetailsButton,
            .checkOutButton, .shareButton, .getDirectionsButton, .callUsButton,
            .requestServicesButton, .messageButton:
            return .button
        case .statusBadgeText, .propertyName, .stayDurationText,
            .pointsEarnedLabel, .hotelBillButtonTitle, .rebookButtonTitle,
            .confirmationNumberLabel, .roomDisplayText, .checkInButtonTitle,
            .modifyReservationButtonTitle, .tripDetailsButtonTitle,
            .checkOutButtonTitle, .shareButtonTitle, .getDirectionsButtonTitle,
            .callUsButtonTitle, .requestServicesTitle, .messageTitle:
            return .staticText
        case .brandLogoImage, .hotelBillButtonIcon, .rebookButtonIcon,
            .checkInButtonIcon, .modifyReservationButtonIcon,
            .tripDetailsButtonIcon, .checkOutButtonIcon, .shareButtonIcon,
            .getDirectionsButtonIcon, .callUsButtonIcon, .requestServicesIcon,
            .messageIcon:
            return .image
        }
    }
}

class TripCardPageObject: BasePageObject<TripCardElements>, TripCardPage {

    private let pastCard: Set<TripCardElements> = [
        .heroImage, .favoriteOverlayButton, .brandLogoImage,
        .statusBadgeText, .hotelBillButton, .hotelBillButtonIcon,
        .hotelBillButtonTitle, .rebookButton, .rebookButtonIcon,
        .rebookButtonTitle,
    ]

    private let currentCard: Set<TripCardElements> = [
        .heroImage, .notificationsButton, .brandLogoImage, .statusBadgeText,
    ]

    override func isShowing() throws -> Bool {
        assertTrue(element(.propertyName).waitForState(.exists))
        let elements: Set<TripCardElements> = [
            .propertyName, .stayDurationText,
        ]
        return try isShowing(elements)
    }

    func isCurrentTripCardShowing() throws -> Self {
        return try assertTrue(isShowing() && isShowing(currentCard))
    }

    func isCheckoutEligibleCardShowing() throws -> Self {
        let checkoutEligible: Set<TripCardElements> = [
            .gridLayout, .tripDetailsButton, .requestServicesButton,
            .messageButton, .getDirectionsButton, .checkOutButton,
            .callUsButton,
        ]
        return try assertTrue(
            isShowing() && isShowing(currentCard) && isShowing(checkoutEligible)
        )
    }

    func isInStayCardShowing() throws -> Self {
        let inStay: Set<TripCardElements> = [
            .gridLayout, .tripDetailsButton, .requestServicesButton, .shareButton,
        ]
        return try assertTrue(
            isShowing() && isShowing(currentCard) && isShowing(inStay)
        )
    }

    func isPreArrivalShowing() throws -> Self {
        let preArrival: Set<TripCardElements> = [
            .listLayout, .modifyReservationButtonIcon,  // Workaround
        ]
        return try assertTrue(
            isShowing() && isShowing(currentCard) && isShowing(preArrival)
        )
    }

    func isCheckInEligibleShowing() throws -> Self {
        let checkIn: Set<TripCardElements> = [
            .listLayout, .checkInButton, .modifyReservationButton,
        ]
        return try assertTrue(
            isShowing() && isShowing(currentCard) && isShowing(checkIn)
        )
    }

    func isPastTripCardShowing() throws -> Self {
        try assertTrue(isShowing(pastCard))
    }

    func isCancelledTripCardShowing() throws -> Self {
        let elements: Set<TripCardElements> = [
            .tripCard, .propertyName, .stayDurationText,
            .confirmationNumberLabel,
        ]
        return try assertTrue(isShowing(elements))
    }

    func viewDetails() -> any TripDetailsPage {
        element(.heroImage).tap()

        return TripDetailsPageObject(app: app)
    }

    func verifyCardText(for element: TripCardElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    // Note: Need to make protocol
    func verifyQuickActionOrder(_ buttons: [TripCardElements]) -> Self {
        if element(.gridLayout).exists {
            assertElementOrder(buttons, orientation: .horizontal)
        } else {
            assertElementOrder(buttons, orientation: .vertical)
        }

        return self
    }

    func viewHotelBill() -> any HotelBillPage {
        element(.hotelBillButton).forceTap()
        return HotelBillPageObject(app: app)
    }
}
