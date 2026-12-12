//
//  PaymentMethodService.swift
//  MarriottBooking
//
//  Created by Tao on 2025/8/14.
//
import Foundation
import UXL
import CommonUI

final class EAPIPaymentMethodService: Sendable {
    private let restAsync: RestAsync

    public init(restAsync: RestAsync) {
        self.restAsync = restAsync
    }

    func addPaymentMethod(_ request: CreatePaymentMethodRequest) async throws -> CreatePaymentMethodResponse {
        let path = "/v3/payment-methods"
            let result: Result<CreatePaymentMethodResponse, EAPIError> = await self.restAsync.request(
                method: .POST,
                path: path,
            headers: ["X-Payment-Tracking-ID": "xxx"],
                params: nil,
                body: request
            )
            return try result.get()
        }

    func fetchPaymentMethod(by id: String) async throws -> FetchPaymentMethodResponseItem {
        let path = "/v3/payment-methods/\(id)"
            let result: Result<FetchPaymentMethodResponseItem, EAPIError> = await self.restAsync.request(
                method: .GET,
                path: path,
            headers: ["X-Payment-Tracking-ID": "xxx"],
                params: nil,
                cachePolicy: .useProtocolCachePolicy
            )
            return try result.get()
        }

    func fetchPaymentMethods(customerId: String) async throws -> FetchPaymentMethodResponse {
        let path = "/v3/consumers/\(customerId)/payment-methods"
        let result: Result<FetchPaymentMethodResponse, EAPIError> = await self.restAsync.request(
            method: .GET,
            path: path,
            headers: ["X-Payment-Tracking-ID": "xxx"],
            params: nil,
            cachePolicy: .useProtocolCachePolicy
        )
        return try result.get()
    }
}

struct CreatePaymentMethodRequest: Codable {
    struct CardType: Codable {
        let code: String
    }

    struct BillingAddress: Codable {
        let postalCode: String?
    }

    struct PaymentProcessAttribute: Codable {
        let key: String
        let value: String
    }

    struct CreditCardRequestBody: Codable {
        struct Expiration: Codable {
            let month: Int
            let year: Int
        }

        let number: String
        let type: CardType
        let creditCardDescription: String?
        let cardHolderName: String
        let expiration: Expiration?
        let cvvCode: String
    }

    let type: CardType
    let creditCards: [CreditCardRequestBody]
    let billingAddress: BillingAddress
    let paymentProcessingAttributes: [PaymentProcessAttribute]
}
struct CreatePaymentMethodResponse: Codable {
    let id: String
    let createTimestamp: String
}
struct FetchPaymentMethodResponseItem: Codable {
    struct CreditCardItem: Codable {
        let number: String
        let lastFourDigits: String
        let expiration: FetchPaymentMethodResponse.PaymentMethodResponseItem.Expiration?
        let type: ItemType
        let cardHolderName: String
    }
    struct ItemType: Codable {
        let code: String
        let description: String?
        let lookup: String?
    }

    let id: String
    let type: ItemType
    let creditCards: [CreditCardItem]

    var paymentMethod: PaymentMethodInfo {
        PaymentMethodInfo(
            id: id,
            cardNumber: creditCards.first?.number ?? "",
            encodedPaymentMethod: nil,
            cardType: .init(rawValue: creditCards.first?.type.code ?? "") ?? .unknown,
            expirationMonth: creditCards.first?.expiration?.month ?? 0,
            expirationYear: creditCards.first?.expiration?.year ?? 0,
            revisionToken: "",
        )
    }

}
struct FetchPaymentMethodResponse: Codable {
    let paymentMethods: [PaymentMethodResponseItem]

    struct PaymentMethodResponseItem: Codable {
        let paymentMethodId: String
        let encodedPaymentMethodData: String
        let expiration: Expiration
        let preferred: Bool
        let panLast4: String
        let revisionToken: String
        struct Expiration: Codable {
            let month: Int
            let year: Int
        }
    }
}
extension FetchPaymentMethodResponse {
    func preferred() -> PaymentMethodResponseItem? {
        paymentMethods.first { $0.preferred }
    }
}
