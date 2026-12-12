//
//  BenefitIcon.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/14/24.
//
import SwiftUI

public enum BenefitIcon: String, Sendable, Codable {
    case airport = "Airport"
    case allSuiteRoom = "AllSuiteRoom"
    case ambassador = "Ambassador"
    case buyPoints = "BuyPoints"
    case carRental = "CarRental"
    case cashAndPoints = "CashAndPoints"
    case giftPoints = "GiftPoints"
    case gift = "Gift"
    case keylessEntry = "KeylessEntry"
    case lateCheckOut = "LateCheckOut"
    case loungeAccess = "LoungeAccess"
    case memberRates = "MemberRates"
    case morePointsOnStays = "MorePointsOnStays"
    case serviceRequest = "ServiceRequest"
    case ultimateReservationGuarantee = "UltimateReservationGuarantee"
    case wifi = "Wifi"
    case your24 = "Your24"
    case stay48HourGuarantee = "48Hour"
    
    func image() -> Image {
        Image(self.rawValue, bundle: .module, label: Text(self.rawValue))
    }
}


