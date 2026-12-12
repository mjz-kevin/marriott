//
//  GuestService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/28/25.
//

import Foundation

enum GuestServiceError: Error {
    case noAltCustomerId
}

protocol GuestService: Sendable {
    func guestProfile() -> any AsyncSequence<GuestInformation, any Error>
    func guestQRCodeStream() -> any AsyncSequence<String, any Error>
    func guestAccountActivity() -> any AsyncSequence<AccountActivityResponse, any Error>
}

struct AccountActivityResponse {
    var activities: [LoyaltyAccountActivity]
}

@Observable
final class Guest {
    let guestService: GuestService
    
    var guestProfile: GuestProfile?
    
    init(service: GuestService = MockGuestService()) {
        self.guestService = service
        
    }
    
    func refreshGuestProfile() async throws {
        for try await guest in guestService.guestProfile() {
            
            
            let guestProfile = GuestProfile(
                customerNumber: guest.loyaltyInformation.rewards.number,
                givenName: guest.givenName,
                surname: guest.surname,
                localGivenName: guest.localeGivenName,
                localSurname: guest.localeSurname,
                features: guest.guestProfile.features
            )
            
            self.guestProfile = guestProfile
        }
    }
}
