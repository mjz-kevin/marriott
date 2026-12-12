//
//  MockGetPaymentMethodsData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/3/25.
//

import Foundation

public struct MockGetPaymentMethodsData {
    
    public static func stubPayments(scenario: PaymentScenario) -> [String: Any] {
        return  scenario.buildPaymentMethods()
    }
    
    public static func getVisa() -> [String: Any] {
        return  [
            "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.payment-methods",
            "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods",
            "paymentMethods": [
                [
                    "encodedPaymentMethodData": "ODY1ZWM1MTctM2YxOC00ZTU5LTk1MTYtYjA5NmY4MjBkY2NkLkNDUkR8RjkyMzYwOTk4MTg2NDExMTFNMjYzMjkxNDMxMTY0OTM0N3wwMTI4fFZ8MTExMQ==",
                    "paymentMethodId": "865ec517-3f18-4e59-9516-b096f820dccd.CCRD",
                    "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods/865ec517-3f18-4e59-9516-b096f820dccd.CCRD",
                    "paymentMethodType": [
                        "code": "CCRD",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
                    ],
                    "preferred": true,
                    "paymentMethodIssuerType": [
                        "code": "V",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
                    ],
                    "panLast4": "1111",
                    "expiration": [
                        "month": 1,
                        "year": 2028
                    ],
                    "tokenizedPAN": "2632914311649347",
                    "freedomPayToken": "9236099818641111",
                    "purpose": [
                        "code": "P",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
                    ],
                    "updateSource": "T",
                    "updateSubsource": "NATIVE MOBILE",
                    "updateTimestamp": "2025-05-13T01:13:19.479Z",
                    "createTimestamp": "2025-05-13T01:13:19.479Z",
                    "revisionToken": "1"
                ]
            ]
        ]
    }
    
    public static func deleteExistingPayment() -> [String: Any] {
        return  [ "status": "deleted"]
    }
    
    public static func postEditPayment() -> [String: Any] {
        return [
            "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.payment-methods",
            "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods",
            "paymentMethods": [
                [
                    "encodedPaymentMethodData": "MjYzMjIyMTkyMzI0OTcyM3wwMjI5fFZ8MDEyMQ==",
                    "paymentMethodId": "a97a7a9e-1116-44fb-9864-36797c7c1357.CCRD",
                    "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods/a97a7a9e-1116-44fb-9864-36797c7c1357.CCRD",
                    "paymentMethodType": [
                        "code": "CCRD",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
                    ],
                    "preferred": true,
                    "paymentMethodIssuerType": [
                        "code": "V",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
                    ],
                    "panLast4": "0121",
                    "expiration": [
                        "month": 2,
                        "year": 2029
                    ],
                    "nickname": "MAKING EDITS",
                    "tokenizedPAN": "2632221923249723",
                    "purpose": [
                        "code": "O",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
                    ],
                    "updateSource": "T",
                    "updateSubsource": "NATIVE MOBILE",
                    "updateTimestamp": "2025-08-05T05:25:27.763Z",
                    "createTimestamp": "2025-08-05T05:25:27.763Z",
                    "revisionToken": "1"
                ],
                [
                    "encodedPaymentMethodData": "MjYzMjMxNzczMzExMjkyMnwwMjI5fFZ8MDQ2NQ==",
                    "paymentMethodId": "e4924414-8d05-47da-a40f-e0b8a2c08327.CCRD",
                    "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods/e4924414-8d05-47da-a40f-e0b8a2c08327.CCRD",
                    "paymentMethodType": [
                        "code": "CCRD",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
                    ],
                    "preferred": false,
                    "paymentMethodIssuerType": [
                        "code": "V",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
                    ],
                    "panLast4": "0465",
                    "expiration": [
                        "month": 2,
                        "year": 2029
                    ],
                    "nickname": "MAKING AN EDIT",
                    "tokenizedPAN": "2632317733112922",
                    "purpose": [
                        "code": "O",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
                    ],
                    "updateSource": "T",
                    "updateSubsource": "NATIVE MOBILE",
                    "updateTimestamp": "2025-08-05T05:28:26.901Z",
                    "createTimestamp": "2025-08-05T05:28:26.901Z",
                    "revisionToken": "1"
                ],
                [
                    "encodedPaymentMethodData": "MjYzMjQ0NTkxMjk1OTQ4M3wwMjI5fE18MDA0OQ==",
                    "paymentMethodId": "354c14f7-42fe-4e8b-81c0-12d7275324a6.CCRD",
                    "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/payment-methods/354c14f7-42fe-4e8b-81c0-12d7275324a6.CCRD",
                    "paymentMethodType": [
                        "code": "CCRD",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
                    ],
                    "preferred": false,
                    "paymentMethodIssuerType": [
                        "code": "M",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
                    ],
                    "panLast4": "0049",
                    "expiration": [
                        "month": 2,
                        "year": 2029
                    ],
                    "nickname": " ",
                    "tokenizedPAN": "2632445912959483",
                    "purpose": [
                        "code": "O",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
                    ],
                    "updateSource": "T",
                    "updateSubsource": "NATIVE MOBILE",
                    "updateTimestamp": "2025-08-05T05:23:57.159Z",
                    "createTimestamp": "2025-08-05T05:22:53.224Z",
                    "revisionToken": "2"
                ]
            ]
        ]
    }
}
