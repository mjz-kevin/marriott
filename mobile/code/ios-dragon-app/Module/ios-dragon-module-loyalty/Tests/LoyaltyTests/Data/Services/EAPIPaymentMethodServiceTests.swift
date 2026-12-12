//
//  EAPIPaymentMethodServiceTests.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/24/25.
//

@testable import Loyalty
import Common
import Testing
import Foundation

@Suite("Payment Method Tests")
struct EAPIPaymentMethodServiceTests {

    @Test func accertifyProfileHeadersMatchAndroidFormat() throws {
        let headers = AccertifyProfileHeaders.make()

        let trackingId = try #require(headers[AccertifyProfileHeaders.paymentTrackingID])
        let deviceToken = try #require(headers[AccertifyProfileHeaders.deviceTrackingToken])

        let trackingParts = trackingId.split(separator: "_")
        #expect(trackingParts.count == 2)
        #expect(UUID(uuidString: String(trackingParts[0])) != nil)
        #expect(trackingParts[1].count == 6)
        #expect(trackingParts[1].allSatisfy(\.isNumber))

        #expect(deviceToken.hasPrefix("mob_ios_"))
        #expect(UUID(uuidString: String(deviceToken.dropFirst("mob_ios_".count))) != nil)
    }
    
    @Test func testGetPaymentList() async throws {
        
    }
    
    
    @Test func paymentMethodInfoMapping() async throws {
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = await .iso8601WithFractionalSeconds


        do {
            let response = try decoder.decode(UXLPaymentMethodsResponse.self, from: #require(MockResponse.paymentMethodsList.data))

            let methods = response.paymentMethods.compactMap { $0.toPaymentMethodInfo()}
            
            print("Payment Methods: \(methods)")
        } catch {
            print("Error: \(error)")
        }
    }
    
    
    @Test func paymentMethodMapping() async throws {
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = await .iso8601WithFractionalSeconds
        
        do {
            let paymentResponse = try decoder.decode(UXLPaymentMethodResponse.self, from: #require(MockResponse.paymentMethodExample.data))
            
            #expect(paymentResponse.panLast4 == "1111")
            #expect(paymentResponse.freedomPayToken == "9408864163561111")
            #expect(paymentResponse.nickname == nil)
            #expect(paymentResponse.preferred)
            #expect(paymentResponse.cardType == .visa)
            #expect(paymentResponse.expirationYear == "29")
            #expect(paymentResponse.expirationMonth == "03")
        } catch {
            print("Error Parsing Example: \(error)")
        }
    }
}
