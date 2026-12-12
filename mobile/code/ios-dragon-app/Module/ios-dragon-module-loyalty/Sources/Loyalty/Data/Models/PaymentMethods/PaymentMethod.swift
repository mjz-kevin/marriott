//
//  PaymentMethod.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/27/25.
//

import Foundation
import CommonUI
import UXL

/// Add / Edit PaymentMethodRequest
struct UXLAddPaymentMethodRequest: Codable {
    
    let ccNumber: String
    let expiration: PaymentMethodRequestExpiration
    let memberInformation: PaymentMethodMemberInformation?
    let nickname: String?
    let panLast4: String
    let paymentIssuerType: PaymentMethodRequestPaymentIssuerType
    let paymentMethodType: PaymentMethodRequestPaymentMethodType
    let preferred: Bool
    let purpose: PaymentMethodRequestPurpose

    init(ccNumber: String, expiration: PaymentMethodRequestExpiration, memberInformation: PaymentMethodMemberInformation?, nickname: String?, panLast4: String, paymentIssuerType: PaymentMethodRequestPaymentIssuerType, paymentMethodType: PaymentMethodRequestPaymentMethodType, preferred: Bool, purpose: PaymentMethodRequestPurpose) {
        self.ccNumber = ccNumber
        self.expiration = expiration
        self.memberInformation = memberInformation
        self.nickname = nickname
        self.panLast4 = panLast4
        self.paymentIssuerType = paymentIssuerType
        self.paymentMethodType = paymentMethodType
        self.preferred = preferred
        self.purpose = purpose
    }
}

struct UXLEditPaymentMethodRequest: Codable {
    
    let expiration: PaymentMethodRequestExpiration
    let nickname: String?
    let paymentIssuerType: PaymentMethodRequestPaymentIssuerType
    let preferred: Bool
    let purpose: PaymentMethodRequestPurpose
    let revisionToken: String?
    
    init(expiration: PaymentMethodRequestExpiration, nickname: String?, paymentIssuerType: PaymentMethodRequestPaymentIssuerType, preferred: Bool, purpose: PaymentMethodRequestPurpose, revisionToken: String) {
        self.expiration = expiration
        self.nickname = nickname
        self.paymentIssuerType = paymentIssuerType
        self.preferred = preferred
        self.purpose = purpose
        self.revisionToken = revisionToken
    }
}

struct PaymentMethodRequestPaymentMethodType: Codable {
    var code: String = "CCRD"
}

struct PaymentMethodRequestExpiration: Codable {
    let month: Int
    let year: Int
}

struct PaymentMethodRequestPaymentIssuerType: Codable {
    let code: String
}

struct PaymentMethodRequestPurpose: Codable {
    let code: String
}

struct PaymentMethodErrorResponse: Codable {
    let messages: [PaymentMethodErrorMessage]
}

struct PaymentMethodErrorMessage: Codable {
    let type: String?
    let message: String?
}

/// PaymentMethodsResponse
struct UXLPaymentMethodsResponse: Codable {
    let paymentMethods: [UXLPaymentMethodResponse]
}


/// PaymentMethodResponse
struct UXLPaymentMethodResponse: Codable {
    let encodedPaymentMethodData: String
    let paymentMethodId: String
    
    private let paymentMethodType: Lookup
    private let paymentMethodIssuerType: Lookup
    private let expiration: Expiration
    private let purpose: Lookup
    
    let preferred: Bool
    let panLast4: String
    let tokenizedPAN: String
    let nickname: String?
    let freedomPayToken: String?
    let updateSource: String
    let updateSubsource: String
    let updateTimestamp: Date?
    let createTimestamp: Date
    let revisionToken: String
    
    private struct Expiration: Codable {
        let month: Int
        let year: Int
    }
    
    private struct Lookup: Codable {
        let code: String
        let lookup: String
    }
    
    public var expirationMonth: String { String(format: "%02d", expiration.month) }
    public var expirationYear: String { String(String(format: "%04d", expiration.year).suffix(2)) }
    
    public var cardType: CardType {
        let type = paymentMethodIssuerType.code
    
        
        return CardType(rawValue: type) ?? .unknown
    }
    
    enum CodingKeys: String, CodingKey {
        case encodedPaymentMethodData
        case paymentMethodId
        case paymentMethodType
        case paymentMethodIssuerType
        case expiration
        case purpose
        case preferred
        case panLast4
        case tokenizedPAN
        case nickname
        case freedomPayToken
        case updateSource
        case updateSubsource
        case updateTimestamp
        case createTimestamp
        case revisionToken
    }
}

extension UXLPaymentMethodResponse: Identifiable {
    var id: String { paymentMethodId }
}

extension UXLPaymentMethodResponse {
    func toPaymentMethodInfo() -> PaymentMethodInfo {
        return .init(id: paymentMethodId,
                     cardNumber: panLast4,
                     encodedPaymentMethod: encodedPaymentMethodData,
                     cardType: cardType,
                     expirationMonth: expiration.month,
                     expirationYear: expiration.year,
                     cardNickname: nickname,
                     primaryCard: preferred,
                     revisionToken: revisionToken,
                     cardPurposeCode: purpose.code
        )
    }
}
//
//extension UXLPaymentMethodResponse: Samplable {
//    var static var sample: UXLPaymentMethodResponse {
//        .init(paymentMethodId: "pm_1234567890abcdef",
//              panLast4: "1234",
//              cardType: "Visa",
//              expiration: .init(month: 12, year: 2025),
//              nickname: "Test Card",
//              preferred: false)
//    }
//}
