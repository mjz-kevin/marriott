//
//  PaymentMethod.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/29/25.
//

import Foundation

// TODO: Determine if payment should be inside reservation or at trip level
// Depends on whether it tracks only reservation payment or includes ongoing charges
struct PaymentMethod {
    var paymentType: Lookup<String>?
    // TODO: or can we just filter for this during mapping since we're only displaying the payment method used for the trip
    var asPayment: Bool = false
    var description: String?
    var creditCard: CreditCard = CreditCard()
    var totalPoints: Int?
}

// MARK: - Nested Types

//extension PaymentMethod {
//    struct CreditCard {
//        var holderName: String?
//        var description: String?
//        var lastFourDigits: String?
//        var expirationDate: ExpirationDate?
//        var type: Lookup<String>?
//    }
//    
//    struct ExpirationDate {
//        var month: Int
//        var year: Int
//    }
//}
