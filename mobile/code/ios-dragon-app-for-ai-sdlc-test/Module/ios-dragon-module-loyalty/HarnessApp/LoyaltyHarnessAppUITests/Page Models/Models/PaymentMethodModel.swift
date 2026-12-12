//
//  PaymentMethodModel.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/14/25.
//

struct PaymentMethodData {
    var cardNumber: String
    var cardType: String
    var expirationDate: String
    var purpose: String
    var nickName: String
    var isPrimary: Bool? = false
}
