//
//  PaymentCardInfo.swift
//  Common
//
//  Created by Bain Kennedy on 04/24/2025.
//

import Foundation

public enum CardType: String, Sendable, Codable {
    case amex = "A"
    case carteBlanche = "C"
    case dinersClub = "D"
    case enroute = "E"
    case masterCard = "M"
    case airPlus = "P"
    case discover = "R"
    case visa = "V"
    case unionPay = "UP"
    case creditBureau = "J"
    case marriottRewardsVisa = "MR"
    case unknown = "UNKNOWN"
    case coBrand = "COBRAND"
}

