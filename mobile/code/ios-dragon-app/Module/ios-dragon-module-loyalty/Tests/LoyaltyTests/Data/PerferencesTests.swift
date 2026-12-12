//
//  PerferencesTests.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/3/25.
//

import Testing
@testable import Loyalty


@Suite("Preferences")
struct PreferencesTests {
    
    @Test func preferenceParsingTests() async throws {
        let mockDataURL = try #require(MockResponse.personalizedStayFeatures.jsonURL)
        let mockFetcher = MockFetcher(queryURLMap: ["DragonGuestStaysFeaturesQuery": mockDataURL])
        
        let uxlService = UXLService(apolloService: mockFetcher)
        
        
        
//        let stayFeaturesQuery = LoyaltyUXLGraph.DragonGuestStaysFeaturesQuery(customerId: "fake_customer_id")
        
        let staysResponse = try #require(await uxlService.guestStayPreferences(altCustomerId: "fake_customer_id"))
        
        print("StaysResponse: \(staysResponse)")
        let value = staysResponse.preference(for: .golf)
        print("Value for golf: \(value ?? "none")")
    }
    
    @Test func preferenceParsingMultiValueTests() async throws {
        let mockDataURL = try #require(MockResponse.personalizedStayFeatures.jsonURL)
        let mockFetcher = MockFetcher(queryURLMap: ["DragonGuestStaysFeaturesQuery": mockDataURL])
        let uxlService = UXLService(apolloService: mockFetcher)
        
        let staysResponse = try #require(await uxlService.guestStayPreferences(altCustomerId: "fake_customer_id"))
        
        let value = staysResponse.preferences(for: .beverage)
        
        #expect(value.contains("JUICE"))
        #expect(value.contains("COFSPCLTY"))
        #expect(value.contains("NONDAIRYMLK"))

    }
    
}

extension Collection where Element == FeatureLookup {
    func preference(for featureGroup: PreferenceFeatureGroup) -> String? {
        let preference = first(where: { pref in
            pref.code.lowercased() == featureGroup.lovCode.lowercased()
        })
        
        return preference?.value
    }
    
    func preferences(for featureGroup: PreferenceFeatureGroup) -> [String] {
        guard let preference = first(where: { $0.code.lowercased() == featureGroup.lovCode.lowercased()}) else { return [] }
        guard let value = preference.value else { return [] }
        
        return value.components(separatedBy: featureGroup.lovDelimiter)
    }
}


