//
//  CreditCard.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import UXL

// MARK: Credit Card

struct CreditCard: Sendable {
//    var id: String { number }

    /// Credit card holder name
    var cardholderName: String?
    /// Credit Card Description
    var description: String?
    // TODO: we're setting this?
    /// Credit card number
//    var number: String?
    /// Credit card last four digits
    var lastFourDigits: String?
    /// Expiration month and year of the credit card
    var expirationDate: ExpirationDate = ExpirationDate()
    /// Credit card type
    var type: Lookup<String>?
}

// MARK: Expiration Date

extension CreditCard {

    struct ExpirationDate: Sendable {
        /// Month in which the credit card expires
        var month: Int?
        /// Year in which the credit card expires
        var year: Int?
    }

}

// MARK: Card Type

//extension CreditCard {
//
//    struct CreditCardType: Sendable {
//        /// Code of the credit card type
//        let code: String
//        /// Description of credit card type
//        let description: String?
//    }
//}
