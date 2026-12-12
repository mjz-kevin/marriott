//
//  ReservationSectionPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/6/25.
//

import UITestUtilities
import XCTest

enum ReservationSectionElements: String, CaseIterable, ElementMappable {
    case yourReservationTitle, roomImages, roomDescription, guestInfo,
        reservationDetailsLabel, reservationDetailsChevron

    case modifyOrCancelReservationButton
    case modifyOrCancelReservationIcon =
        "modifyOrCancelReservationButton.linkItemIcon"
    case modifyOrCancelReservationText =
        "modifyOrCancelReservationButton.linkItemText"
    case modifyOrCancelReservationChevron =
        "modifyOrCancelReservationButton.linkItemChevron"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .yourReservationTitle, .roomDescription, .guestInfo,
            .reservationDetailsLabel, .modifyOrCancelReservationText:
            return .staticText
        case .roomImages:
            return .other
        case .reservationDetailsChevron, .modifyOrCancelReservationIcon,
            .modifyOrCancelReservationChevron:
            return .image
        case .modifyOrCancelReservationButton:
            return .button
        }
    }
}

class ReservationSectionPageObject: BasePageObject<ReservationSectionElements>,
    ReservationSectionPage
{

    private var reservationElements: Set<ReservationSectionElements> {
        Set(ReservationSectionElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        return try isShowing(reservationElements)
    }
    
    func verifyReservationText(
        for element: ReservationSectionElements,
        with label: String
    )
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

}
