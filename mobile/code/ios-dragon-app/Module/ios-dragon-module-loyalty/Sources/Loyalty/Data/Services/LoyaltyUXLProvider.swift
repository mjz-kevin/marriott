//
//  LoyaltyUXLProvider.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/16/25.
//

import UXL

protocol LoyaltyUXLProvider {
    func guestProfile(for altCustomerId: String) async throws -> GuestInformation
    func guestSignOut() async throws

    
    // Lookups
    func lookups(by lookupTypes: [UXLGraph.LookupType]) async throws -> [LookupGroup]
}
