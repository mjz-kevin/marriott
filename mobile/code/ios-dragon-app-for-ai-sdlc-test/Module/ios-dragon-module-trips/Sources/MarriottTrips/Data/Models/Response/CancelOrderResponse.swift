//
//  CancelOrderResponse.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/2/25.
//

enum CancelOrderResponse: Sendable {
    
    case confirmationRequired(MonetaryAmount)
    case confirmed(CancelOrderConfirmation)
    
}

enum CancelOrderError: Error, Sendable {
    case userInput(message: String?)
    case unauthenticatedTravelAgent(message: String?)
    case invalidOrderId(message: String?)
    case invalidOrderLineItemId(message: String?)
    case notFound(message: String?)
    case arrivalTimeNotice(message: String?)
    case invalidParkingOption(message: String?)
    case unknown(code: String?, message: String?)
}

struct CancelOrderConfirmation {
    var cancellationNumber: String
}
