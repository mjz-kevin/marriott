//
//  PaymentMethodsDataHelper.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/5/25.
//

import Foundation

public enum PaymentMethodIssuerType: String, CaseIterable {
    case visa = "V"
    case masterCard = "M"
    case discover = "R"
    case amex = "A"

    var lookUp: String {
        "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
    }
}

public enum Purpose: String, CaseIterable {
    case business = "B"
    case personal = "P"
    case other = "O"

    var lookUp: String {
        "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
    }
}

public enum PaymentScenario {
    case defaultPayment
    case customPayment(
        paymentMethodIssuerType: PaymentMethodIssuerType? = nil,
        preferred: Bool? = nil,
        expirationMonth: Int? = nil,
        expirationYear: Int? = nil,
        purpose: Purpose? = nil,
        cardNumber: String? = nil,
        nickname: String? = nil
    )
    case expired
    case expiringSoon
    case noPaymentMethods
    case multiplePaymentMethods([PaymentScenario])

    public func buildPaymentMethods() -> [String: Any] {
        switch self {
        case .defaultPayment:
            return buildPaymentMethodsResponse()
        case .customPayment(
            let paymentMethodIssuerType,
            let preferred,
            let expirationMonth,
            let expirationYear,
            let purpose,
            let cardNumber,
            let nickname
        ):
            return buildPaymentMethodsResponse(
                paymentMethodIssuerType: paymentMethodIssuerType,
                preferred: preferred,
                expirationMonth: expirationMonth,
                expirationYear: expirationYear,
                purpose: purpose,
                cardNumber: cardNumber,
                nickname: nickname
            )

        case .expiringSoon:
            let currentDate = Date()
            let calendar = Calendar.current
            let currentMonth = calendar.component(.month, from: currentDate)
            let currentYear = calendar.component(.year, from: currentDate)

            let expiredMonth =
                currentMonth < 12 ? currentMonth + 1 : currentMonth
            let expiredYear = currentYear < 12 ? currentYear : currentYear

            return buildPaymentMethodsResponse(
                expirationMonth: expiredMonth,
                expirationYear: expiredYear
            )

        case .expired:
            return buildPaymentMethodsResponse(
                expirationMonth: 1,
                expirationYear: 2011
            )

        case .noPaymentMethods:
            return [
                "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.payment-methods",
                "href":
                    "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods",
                "paymentMethods": [],
            ]

        case .multiplePaymentMethods(let scenarios):
            let paymentMethods = scenarios.flatMap {
                scenario -> [[String: Any]] in
                let paymentMethodResponse = scenario.buildPaymentMethods()
                if let paymentsArray = paymentMethodResponse["paymentMethods"]
                    as? [[String: Any]]
                {
                    return paymentsArray
                }
                return []
            }
            return [
                "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.payment-methods",
                "href":
                    "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods",
                "paymentMethods": paymentMethods,
            ]
        }
    }

    private func buildPaymentMethodsResponse(
        paymentMethodIssuerType: PaymentMethodIssuerType? = nil,
        preferred: Bool? = nil,
        expirationMonth: Int? = 1,
        expirationYear: Int? = 2028,
        purpose: Purpose? = nil,
        cardNumber: String? = nil,
        nickname: String? = nil
    ) -> [String: Any] {
        return [
            "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.payment-methods",
            "href":
                "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods",
            "paymentMethods": [
                buildSinglePaymentMethodResponse(
                    paymentMethodIssuerType: paymentMethodIssuerType,
                    preferred: preferred,
                    expirationMonth: expirationMonth,
                    expirationYear: expirationYear,
                    purpose: purpose,
                    cardNumber: cardNumber,
                    nickname: nickname
                )
            ],
        ]
    }

    private func buildSinglePaymentMethodResponse(
        paymentMethodIssuerType: PaymentMethodIssuerType? = nil,
        preferred: Bool? = nil,
        expirationMonth: Int? = nil,
        expirationYear: Int? = nil,
        purpose: Purpose? = nil,
        cardNumber: String? = nil,
        nickname: String? = nil
    ) -> [String: Any] {

        let currentDate = Date()
        let calendar = Calendar.current
        let defaultMonth = calendar.component(.month, from: currentDate)
        let defaultYear = calendar.component(.year, from: currentDate) + 4

        let selectedIssuerType = paymentMethodIssuerType ?? .visa
        let seletedPurpose = purpose ?? .personal

        func tokenPan() -> String {
            return String(
                (0..<16).map { _ in
                    String(Int.random(in: 0...9))
                }.joined()
            )
        }

        return [
            "encodedPaymentMethodData":
                "YTk3YTdhOWUtMTExNi00NGZiLTk4NjQtMzY3OTdjN2MxMzU3LkNDUkR8TTI2MzIyMjE5MjMyNDk3MjN8MDIyOXxWfDAxMjE=",
            "paymentMethodId":
                "a97a7a9e-\(Int.random(in: 0...1000))-44fb-\(Int.random(in: 0...1000))-36797c7c1357.CCRD",
            "href":
                "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods/a97a7a9e-1116-44fb-9864-36797c7c1357.CCRD",
            "paymentMethodType": [
                "code": "CCRD",
                "lookup":
                    "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types",
            ],
            "preferred": preferred ?? false,
            "paymentMethodIssuerType": [
                "code": selectedIssuerType.rawValue,
                "lookup": selectedIssuerType.lookUp,
            ],
            "panLast4": cardNumber != nil
                ? String(cardNumber!.suffix(4)) : "1111",

            "expiration": [
                "month": expirationMonth ?? defaultMonth,
                "year": expirationYear ?? defaultYear,
            ],
            "nickname": nickname ?? "",
            "tokenizedPAN": tokenPan(),
            "purpose": [
                "code": seletedPurpose.rawValue,
                "lookup": seletedPurpose.lookUp,
            ],
            "updateSource": "T",
            "updateSubsource": "NATIVE MOBILE",
            "updateTimestamp": ISO8601DateFormatter().string(from: currentDate),
            "createTimestamp": ISO8601DateFormatter().string(from: currentDate),
            "revisionToken": "1",
        ]
    }
}
