//
//  PaymentMethodForm.swift
//  Loyalty
//
//  Created by James Kennedy on 4/25/25.
//


import Foundation
import Common


enum PaymentMethodType: String, Codable {
    case creditCard = "CCRD"
}

// MARK: - PaymentForm
struct PaymentForm {
    let panLast4: String
    let ccNumber: String
    let memberInformation: MemberInformation?
    let paymentIssuerType: CodeType<CardType>
    let paymentMethodType: CodeType<PaymentMethodType> = CodeType(code: .creditCard)
    let nickname: String
    let purpose: CodeType<PaymentMethodPurpose>
    let cvvCode: String
    let billingAddress: BillingAddress
    let expiration: Expiration
    let preferred: Bool
}

// MARK: - BillingAddress
struct BillingAddress: Codable {
    let postalCode: String
}

// MARK: - Expiration
struct Expiration: Codable {
    let month, year: Int
}

// MARK: - MemberInformation
struct MemberInformation: Codable {
    let memberEmailAddress, memberCountry, memberCity, memberID: String
    let memberLevel, memberPostalCode: String

    enum CodingKeys: String, CodingKey {
        case memberEmailAddress, memberCountry, memberCity
        case memberID = "memberId"
        case memberLevel, memberPostalCode
    }
}

// MARK: - CodeType
//struct CodeType: Codable {
//    let code: String
//}

struct CodeType<Wrapped: RawRepresentable & Codable>: Codable where Wrapped.RawValue: Codable {
    var code: Wrapped
}


enum PaymentMethodPurpose: String, Codable {
    case personal = "P"
    case business = "B"
    case other = "O"
}




struct PaymentMethodMemberInformation: Codable {
    var memberEmailAddress: String
    var memberCountry: String
    var memberCity: String
    var memberId: String
    var memberLevel: String
    var memberPostalCode: String
}



//{
//  "panLast4": "1111",
//  "ccNumber": "4111111111111111",
//  "memberInformation": {
//    "memberEmailAddress": "JMKEN093@MARRIOTT.COM",
//    "memberCountry": "US",
//    "memberCity": "THOUSAND OAKS",
//    "memberId": "558456812",
//    "memberLevel": "MRD",
//    "memberPostalCode": "91320"
//  },
//  "paymentIssuerType": {
//    "code": "V"
//  },
//  "paymentMethodType": {
//    "code": "CCRD"
//  },
//  "nickname": "Personal VISA",
//  "purpose": {
//    "code": "P"
//  },
//  "cvvCode": "",
//  "billingAddress": {
//    "postalCode": "91320"
//  },
//  "expiration": {
//    "month": 11,
//    "year": 2029
//  },
//  "preferred": false
//}
