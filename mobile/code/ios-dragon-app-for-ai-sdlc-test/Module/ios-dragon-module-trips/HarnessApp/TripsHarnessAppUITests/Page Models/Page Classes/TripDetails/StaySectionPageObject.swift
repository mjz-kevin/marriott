//
//  StaySectionPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/4/25.
//

import UITestUtilities
import XCTest

enum StaySectionElements: String, CaseIterable, ElementMappable {
    case stayMessage, arrivalDay, lengthOfStayIcon, departureDay, arrivalTime,
        lengthOfStay, departureTime

    case requestServicesActionButton
    case requestServicesActionIcon =
        "requestServicesActionButton.quickActionIcon"
    case requestServicesActionTitle =
        "requestServicesActionButton.quickActionTitle"

    case reserveAnUberRideActionButton
    case reserveAnUberRideIcon = "reserveAnUberRideActionButton.quickActionIcon"
    case reserveAnUberRideTitle =
        "reserveAnUberRideActionButton.quickActionTitle"

    case addToWishlistActionButton
    case addToWishlistIcon = "addToWishlistActionButton.quickActionIcon"
    case addToWishlistTitle = "addToWishlistActionButton.quickActionTitle"

    case shareButton
    case shareIcon = "shareButton.quickActionIcon"
    case shareTitle = "shareButton.quickActionTitle"

    case addToCalendarButton
    case addToCalendarIcon = "addToCalendarButton.quickActionIcon"
    case addToCalendarTitle = "addToCalendarButton.quickActionTitle"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .stayMessage, .arrivalDay, .departureDay, .arrivalTime,
            .lengthOfStay, .departureTime, .reserveAnUberRideTitle,
            .addToWishlistTitle, .shareTitle, .addToCalendarTitle,
            .requestServicesActionTitle:
            return .staticText
        case .lengthOfStayIcon, .reserveAnUberRideIcon, .addToWishlistIcon,
            .shareIcon, .addToCalendarIcon, .requestServicesActionIcon:
            return .image
        case .reserveAnUberRideActionButton, .addToWishlistActionButton,
            .shareButton, .addToCalendarButton, .requestServicesActionButton:
            return .button
        }
    }
}

class StaySectionPageObject: BasePageObject<StaySectionElements>,
    StaySectionPage
{

    private let actionButtons: Set<StaySectionElements> = [
        .shareButton, .addToCalendarButton, .requestServicesActionButton,
        .addToWishlistActionButton,
    ]

    private var stayElements: Set<StaySectionElements> {
        Set(StaySectionElements.allCases).subtracting(actionButtons)
    }

    override func isShowing() throws -> Bool {
        return try isShowing(stayElements)
    }

    func verifyStayText(for element: StaySectionElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    func verifyQuickActionOrder(_ buttons: [StaySectionElements]) -> Self {
        assertElementOrder(buttons, orientation: .horizontal)
        return self
    }
}
