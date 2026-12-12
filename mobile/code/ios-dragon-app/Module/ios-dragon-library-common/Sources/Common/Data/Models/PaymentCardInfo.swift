//
//  PaymentCardInfo.swift
//  Common
//
//  Created by Bain Kennedy on 04/24/2025.
//

import Foundation 

public struct PaymentCardInfo: Identifiable, Sendable, Codable {
    public let id: UUID
    public var cardNumber: String
    public var cardType: CardType
    public var expirationMonth: Int
    public var expirationYear: Int
    public var cardNickname: String?
    public var primaryCard: Bool = false
    
    public init(id: UUID = UUID(), cardNumber: String, cardType: CardType, expirationMonth: Int, expirationYear: Int, cardNickname: String? = nil, primaryCard: Bool = false) {
        self.id = id
        self.cardNumber = cardNumber 
        self.cardType = cardType 
        self.expirationMonth = expirationMonth
        self.expirationYear = expirationYear
        self.cardNickname = cardNickname
        self.primaryCard = primaryCard
    }
}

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

