//
//  LookupDataTests.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import Testing
@testable import Loyalty

@Test
func lookupCountriesTests() throws {
    let countries = LookupData.countries()
    #expect(countries.count > 0)
}
