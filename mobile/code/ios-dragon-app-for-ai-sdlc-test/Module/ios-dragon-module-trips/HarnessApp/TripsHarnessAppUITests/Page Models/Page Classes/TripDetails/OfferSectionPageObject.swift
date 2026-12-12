//
//  OfferSectionPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/7/25.
//

import UITestUtilities
import XCTest

enum OfferSectionElements: String, CaseIterable, ElementMappable {
    case offersTitle, exclusiveOffersLabel

    var elementType: XCUIElement.ElementType {
        switch self {
        case .offersTitle, .exclusiveOffersLabel:
            return .staticText
        }
    }
}

class OfferSectionPageObject: BasePageObject<OfferSectionElements>,
    OfferSectionPage
{

    private var offerElements: Set<OfferSectionElements> {
        Set(OfferSectionElements.allCases)
    }

    override func isShowing() throws -> Bool {
        return try isShowing(offerElements)
    }

    func verifyOfferText(for element: OfferSectionElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

}
