//
//  HotelSectionPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 10/5/25.
//

import UITestUtilities
import XCTest

enum HotelSectionElements: String, CaseIterable, ElementMappable {
    case diningLabel, viewAllButton, viewAllLabel, viewAllChevron,
        diningCarouselView
    case whileYoureHereLabel

    case fitnessActivityButton
    case fitnessActivityImage = "fitnessActivityButton.activityImage"
    case fitnessActivityTitle = "fitnessActivityButton.activityTitle"

    case hotelDetailsInfoButton
    case hotelDetailsInfoIcon = "hotelDetailsInfoButton.linkItemIcon"
    case hotelDetailsInfoText = "hotelDetailsInfoButton.linkItemText"
    case hotelDetailsInfoChevron = "hotelDetailsInfoButton.linkItemChevron"

    case parkingAndTransitInfoButton
    case parkingAndTransitInfoIcon = "parkingAndTransitInfoButton.linkItemIcon"
    case parkingAndTransitInfoText = "parkingAndTransitInfoButton.linkItemText"
    case parkingAndTransitInfoChevron =
        "parkingAndTransitInfoButton.linkItemChevron"

    case planYourStayInfoButton
    case planYourStayInfoIcon = "planYourStayInfoButton.linkItemIcon"
    case planYourStayInfoText = "planYourStayInfoButton.linkItemText"
    case planYourStayInfoChevron = "planYourStayInfoButton.linkItemChevron"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .diningLabel, .viewAllLabel, .whileYoureHereLabel,
            .fitnessActivityTitle, .hotelDetailsInfoText,
            .parkingAndTransitInfoText, .planYourStayInfoText:
            return .staticText
        case .viewAllButton, .fitnessActivityButton, .hotelDetailsInfoButton,
            .parkingAndTransitInfoButton, .planYourStayInfoButton:
            return .button
        case .viewAllChevron, .fitnessActivityImage, .hotelDetailsInfoIcon,
            .hotelDetailsInfoChevron, .parkingAndTransitInfoIcon,
            .parkingAndTransitInfoChevron, .planYourStayInfoIcon,
            .planYourStayInfoChevron:
            return .image
        case .diningCarouselView:
            return .scrollView
        }
    }
}

class HotelSectionPageObject: BasePageObject<HotelSectionElements>,
    HotelSectionPage
{
    private let activityItems: Set<HotelSectionElements> = [
        .fitnessActivityButton, .fitnessActivityImage, .fitnessActivityTitle
    ]

    private var hotelElements: Set<HotelSectionElements> {
        Set(HotelSectionElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        return try isShowing(hotelElements.subtracting(activityItems))
    }
    
    func verifyHotelText(for element: HotelSectionElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

}
