//
//  ReservationDetailsPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/28/25.
//

import UITestUtilities
import XCTest

enum TripDetailsElements: String, CaseIterable, ElementMappable {
    case backButton, notificationButton, alertButton, phoneButton,
        directionsButton, propertyBrandName, brandLogo
    case primaryImage
    case staySection, loyaltyInfo, hotelSection, reservationSection, offersSection
    case loyaltyInfoButton, loyaltyIcon, tierLevel, privilegeDescription, loyaltyChevron

    var elementType: XCUIElement.ElementType {
        switch self {
        case .backButton, .notificationButton, .alertButton, .phoneButton,
                    .directionsButton, .loyaltyInfoButton:
            return .button
            case .primaryImage, .staySection, .loyaltyInfo, .hotelSection, .reservationSection, .offersSection, .loyaltyIcon:
            return .other
            case .propertyBrandName, .tierLevel, .privilegeDescription:
            return .staticText
            case .brandLogo, .loyaltyChevron:
                return .image
        }
    }
}

class TripDetailsPageObject: BasePageObject<TripDetailsElements>,
    TripDetailsPage
{
    private var detailElements: Set<TripDetailsElements> {
        Set(TripDetailsElements.allCases)
    }

    override func isShowing() throws -> Bool {
        return try isShowing(detailElements)
    }

    func verifyDetailText(for element: TripDetailsElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    func viewStaySection() -> any StaySectionPage {
        return StaySectionPageObject(app: app)
    }
    
    func viewHotelSection() -> any HotelSectionPage {
        let hotelSection = app.descendant(withType: .button, id: "fitnessActivityButton")
        app.scrollTo(element: hotelSection, direction: .down, maxScroll: 1)
        return HotelSectionPageObject(app: app)
    }
    
    func viewReservationSection() -> any ReservationSectionPage {
        let reservationSection = app.descendant(withType: .button, id: "modifyOrCancelReservationButton")
        app.scrollTo(element: reservationSection, direction: .down, velocity: .fast, maxScroll: 3)
        return ReservationSectionPageObject(app: app)
    }
    
    func viewOfferSection() -> any OfferSectionPage {
        let offersSection = app.descendant(withType: .staticText, id: "offersTitle")
        app.scrollTo(element: offersSection, direction: .down, maxScroll: 3)
        return OfferSectionPageObject(app: app)
    }

    //    func viewDetailsInformtion() -> any DetailsInformationPage {
    //        return DetailsInformationPageObject(app: app)
    //    }
    //
    //    func viewPaymentInformtion() -> any PaymentInformationPage {
    //        return PaymentInformationPageObject(app: app)
    //    }
    //
    //    func viewCancelModifyInformtion() -> any CancelModifyInformationPage {
    //        return CancelModifyInformationPageObject(app: app)
    //    }
    //
    //    func viewAdditionalInformation() -> any AdditionalInformationPage {
    //        return AdditionalInformationPageObject(app: app)
    //    }
}
