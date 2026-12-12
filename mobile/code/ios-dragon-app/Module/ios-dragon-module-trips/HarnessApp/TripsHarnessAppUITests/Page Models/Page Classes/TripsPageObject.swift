//
//  TripsPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

enum TripsElements: String, CaseIterable, ElementMappable {
    case tripsHeader
    case currentSegment
    case pastSegment
    case cancelledSegment
    
    case missingStayTooltip
    case tooltipSubtitle
    case missingStayText
    
    case findReservationButton
    case findMissingStayButton
    case dismissButton
    
    case emptyStateImage
    case emptyStateBodyText
    case primaryButton

    var elementType: XCUIElement.ElementType {
        switch self {
            case .tripsHeader, .tooltipSubtitle, .missingStayText, .emptyStateBodyText:
                return .staticText
            case .currentSegment, .pastSegment, .cancelledSegment:
                return .other
            case .missingStayTooltip, .findReservationButton,
                    .findMissingStayButton, .primaryButton:
                return .button
            case .dismissButton, .emptyStateImage:
                return .image
        }
    }
}

// Will Act as a place for common states
class TripsPageObject: BasePageObject<TripsElements>, TripsPage {

    private let baseElements: Set<TripsElements> = [
        .tripsHeader, .currentSegment, .pastSegment, .cancelledSegment,
    ]

    override func isShowing() throws -> Bool {
        try isShowing(baseElements)
    }

    func selectCurrentTrips() -> any CurrentTripsPage {
        element(.currentSegment).forceTap()
        return CurrentTripsPageObject(app: app)
    }

    func selectPastTrips() -> any PastTripsPage {
        element(.pastSegment).forceTap()
        return PastTripsPageObject(app: app)
    }

    func selectCanceledTrips() -> any CanceledPage {
        element(.cancelledSegment).forceTap()
        return CanceledPageObject(app: app)
    }
    
    func verifyTripsText(for element: TripsElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
}
