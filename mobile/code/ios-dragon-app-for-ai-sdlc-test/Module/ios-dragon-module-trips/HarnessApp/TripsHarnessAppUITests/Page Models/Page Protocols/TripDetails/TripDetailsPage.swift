//
//  ReservationDetailsPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/28/25.
//

import UITestUtilities

protocol TripDetailsPage: BasePage {
    // Verification
    @discardableResult
    func verifyDetailText(for element: TripDetailsElements, with label: String) -> Self
    
    // Interaction
    func viewStaySection() -> any StaySectionPage
    func viewHotelSection() -> any HotelSectionPage
    func viewReservationSection() -> any ReservationSectionPage
    func viewOfferSection() -> any OfferSectionPage
    
//    func viewDetailsInformtion() -> DetailsInformationPage
//    func viewPaymentInformtion() -> PaymentInformationPage
//    func viewCancelModifyInformtion() -> CancelModifyInformationPage
//    func viewAdditionalInformation() -> AdditionalInformationPage
}
