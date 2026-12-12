//
//  TripCardPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

protocol TripCardPage: BasePage {
    // Verification
    func isCurrentTripCardShowing() throws -> Self
    func isCheckoutEligibleCardShowing() throws -> Self
    func isInStayCardShowing() throws -> Self
    func isPreArrivalShowing() throws -> Self
    func isCheckInEligibleShowing() throws -> Self
    func isPastTripCardShowing() throws -> Self
    func isCancelledTripCardShowing() throws -> Self
    @discardableResult
    func verifyCardText(for element: TripCardElements, with label: String) -> Self
    @discardableResult
    func verifyQuickActionOrder(_ buttons: [TripCardElements]) -> Self
        
    // Interaction
    func viewDetails() -> TripDetailsPage
    func viewHotelBill() -> any HotelBillPage
}
