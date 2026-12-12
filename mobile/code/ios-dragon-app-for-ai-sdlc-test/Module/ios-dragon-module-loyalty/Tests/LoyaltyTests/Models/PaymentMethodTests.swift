//
//  PaymentMethodTests.swift
//  MarriottLoyaltyTests
//
//  Created by Bain Kennedy on 4/4/25.
//

import Testing
@testable import Loyalty
import Foundation

@Test
func paymentMethodCodableTests() async throws {
    let fileURL = try #require(Bundle.module.url(forResource: "paymentMethodsList", withExtension: "json"), "paymentMethodList.json could not be loaded")
    let data = try Data(contentsOf: fileURL)
    
    let decoder = JSONDecoder()
    decoder.dateDecodingStrategy = await .iso8601WithFractionalSeconds

    do {
        let paymentMethods: [UXLPaymentMethodResponse] = try decoder.decode(UXLPaymentMethodsResponse.self, from: data).paymentMethods
        
        #expect(paymentMethods.count == 3, "Expected 3 payment methods")
    } catch {
        print("Error Decoding JSON: \(error)")
        throw error
    }
    
}

import Foundation

extension JSONDecoder.DateDecodingStrategy {
    @MainActor
    static let iso8601WithFractionalSeconds: JSONDecoder.DateDecodingStrategy = .custom { decoder in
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

enum ISO8601WithFractionalSecondsFormatter {
    @MainActor
    static let shared: ISO8601DateFormatter = {
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return formatter
    }()
}
