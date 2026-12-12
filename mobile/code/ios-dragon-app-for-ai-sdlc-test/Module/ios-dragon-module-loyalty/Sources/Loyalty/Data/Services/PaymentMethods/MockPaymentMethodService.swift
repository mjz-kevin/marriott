//
//  MockPaymentMethodService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/28/25.
//

import Foundation
import CommonUI
import Common
import SwiftUI

struct MockPaymentServiceTrait: PreviewModifier {
    static func makeSharedContext() async throws -> () {
        
    }
    
    func body(content: Content, context: Void) -> some View {
        content
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    static let mockPaymentService: Self = .modifier(MockPaymentServiceTrait())
}

struct MockPaymentMethodService: PaymentMethodService {
    func delete(paymentMethodId: String) async throws {}
    
    var mockPaymentMethods: [UXLPaymentMethodResponse] = []
    
    init() {
        let jsonData = mockPaymentMethodServiceGetJSON.data(using: .utf8)!
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601WithFractionalSeconds()
        
        let methodsResponse = try! decoder.decode(UXLPaymentMethodsResponse.self, from: jsonData)
        self.mockPaymentMethods = methodsResponse.paymentMethods
        
    }
    
    func retrievePaymentMethods() -> AsyncThrowingStream<[UXLPaymentMethodResponse], any Error> {
        AsyncThrowingStream { continuation in
            Task {
                try await Task.sleep(nanoseconds: 1_000_000_000)
                let firstItems = mockPaymentMethods.dropLast()
                
                continuation.yield(Array(firstItems))
                
                try await Task.sleep(nanoseconds: 3_000_000_000)
                
                continuation.yield(mockPaymentMethods)
                
                continuation.finish()
            }
        }
    }
    
    func add(request: UXLAddPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse] {
        
        return []
    }
    
    func update(paymentMethodId: String, request: UXLEditPaymentMethodRequest) async throws -> [UXLPaymentMethodResponse] {
        return []
    }
    
    
}

let mockPaymentMethodServiceGetJSON = """
{
  "id": "896B6B17BC863871AC7FB434B4334D5D6.U1.payment-methods",
  "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/896B6B17BC863871AC7FB434B4334D5D6.U1/payment-methods",
  "paymentMethods": [
    {
      "encodedPaymentMethodData": "YjZkN2I1ZjktODUzMS00M2RiLThmZDUtMWIxNmUwZjdmNTRiLkNDUkR8Rjk0MDQ0NTY4MjE4NjU1NTZNMjYzMjE0MjU5MzE5MTMyN3wwNTI4fFZ8NTU1Ng==",
      "paymentMethodId": "b6d7b5f9-8531-43db-8fd5-1b16e0f7f54b.CCRD",
      "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/896B6B17BC863871AC7FB434B4334D5D6.U1/payment-methods/b6d7b5f9-8531-43db-8fd5-1b16e0f7f54b.CCRD",
      "paymentMethodType": {
        "code": "CCRD",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
      },
      "preferred": true,
      "paymentMethodIssuerType": {
        "code": "V",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
      },
      "panLast4": "5556",
      "expiration": {
        "month": 5,
        "year": 2028
      },
      "nickname": "TEST CARD 2",
      "tokenizedPAN": "2632142593191327",
      "freedomPayToken": "9404456821865556",
      "purpose": {
        "code": "P",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
      },
      "updateSource": "T",
      "updateSubsource": "NATIVE MOBILE",
      "updateTimestamp": "2025-04-25T23:54:25.925Z",
      "createTimestamp": "2025-04-25T23:54:25.925Z",
      "revisionToken": "1"
    },
    {
      "encodedPaymentMethodData": "ODI2ZjhiMjEtODQ5ZC00ZTk2LWJmNDktN2M5NWM5MzIwNmI5LkNDUkR8Rjk0MDg4NjQxNjM1NjExMTFNMjYzMjg0MjU3NTk3MDU5N3wwOTI5fFZ8MTExMQ==",
      "paymentMethodId": "826f8b21-849d-4e96-bf49-7c95c93206b9.CCRD",
      "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/896B6B17BC863871AC7FB434B4334D5D6.U1/payment-methods/826f8b21-849d-4e96-bf49-7c95c93206b9.CCRD",
      "paymentMethodType": {
        "code": "CCRD",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
      },
      "preferred": false,
      "paymentMethodIssuerType": {
        "code": "V",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
      },
      "panLast4": "1111",
      "expiration": {
        "month": 9,
        "year": 2029
      },
      "nickname": "EDGERUNNER",
      "tokenizedPAN": "2632842575970597",
      "freedomPayToken": "9408864163561111",
      "purpose": {
        "code": "P",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
      },
      "updateSource": "T",
      "updateSubsource": "NATIVE MOBILE",
      "updateTimestamp": "2025-04-25T23:54:25.925Z",
      "createTimestamp": "2025-04-25T22:37:58.715Z",
      "revisionToken": "4"
    },
    {
      "encodedPaymentMethodData": "NjIzN2JmOGQtOTQwMy00NTA4LWIxZGMtMWUwOWNmNDQ0YTRjLkNDUkR8RjkyMzYwOTk4MTg2NDExMTFNMjYzMjkxNDMxMTY0OTM0N3wxMjI4fFZ8MTExMQ==",
      "paymentMethodId": "6237bf8d-9403-4508-b1dc-1e09cf444a4c.CCRD",
      "href": "https://gatewaydsaptst1.marriott.com/v3/consumers/896B6B17BC863871AC7FB434B4334D5D6.U1/payment-methods/6237bf8d-9403-4508-b1dc-1e09cf444a4c.CCRD",
      "paymentMethodType": {
        "code": "CCRD",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-method-code-types"
      },
      "preferred": false,
      "paymentMethodIssuerType": {
        "code": "V",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/payment-issuer-types"
      },
      "panLast4": "1111",
      "expiration": {
        "month": 12,
        "year": 2028
      },
      "nickname": "TEST CARD NAME",
      "tokenizedPAN": "2632914311649347",
      "freedomPayToken": "9236099818641111",
      "purpose": {
        "code": "O",
        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/purpose-types"
      },
      "updateSource": "T",
      "updateSubsource": "NATIVE MOBILE",
      "updateTimestamp": "2025-04-24T22:24:22.814Z",
      "createTimestamp": "2025-04-24T22:24:22.814Z",
      "revisionToken": "1"
    }
  ]
}
"""


extension JSONDecoder.DateDecodingStrategy {
    static func iso8601WithFractionalSeconds() -> JSONDecoder.DateDecodingStrategy {
        .custom { decoder in
            let container = try decoder.singleValueContainer()
            let dateString = try container.decode(String.self)
            
            let formatter = ISO8601DateFormatter()
            formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
            
            
            guard let date = formatter.date(from: dateString) else {
                throw DecodingError.dataCorruptedError(
                    in: container,
                    debugDescription: "Invalid ISO 8601 date with fractional seconds: \(dateString)"
                )
            }
            
            return date
        }
    }
}
