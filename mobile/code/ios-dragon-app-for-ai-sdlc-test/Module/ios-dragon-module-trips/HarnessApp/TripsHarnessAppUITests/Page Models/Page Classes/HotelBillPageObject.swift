//
//  HotelBillPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/2/25.
//

import UITestUtilities
import XCTest

enum HotelBillElements: String, CaseIterable, ElementMappable {
    case headerDefaulText
    case reasonText
    case propertyName
    case hotelContact
    case unavailableFooterText
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .headerDefaulText, .reasonText, .propertyName, .hotelContact, .unavailableFooterText:
                return .staticText
        }
    }
}

// Will Act as a place for common states
class HotelBillPageObject: BasePageObject<HotelBillElements>, HotelBillPage {
    private var baseElements: Set<HotelBillElements> {
        Set(HotelBillElements.allCases)
    }

    override func isShowing() throws -> Bool {
        try isShowing(baseElements)
    }

    func verifyText(for element: HotelBillElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func callContact() -> Self {
        element(.hotelContact).forceTap()
        return self
    }
    
    func navigateBack() -> any TripCardPage {
        app.navigationBars.buttons.firstMatch
            .forceTap()
        return TripCardPageObject(app: app)
    }
}
