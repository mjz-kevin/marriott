//
//  GuestInformationTests.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/5/25.
//

import Testing
@testable import Loyalty

struct GuestInformationTests {
    
    @Test func displayNameInsertsSpaceBetweenGivenAndSurname() {
        let guestInformation = GuestInformation(
            altCustomerId: "",
            loyaltyInformation: .sample,
            guestProfile: .chineseProfile,
            contactInformation: .sample,
            subscriptions: [],
            communicationOptions: []
        )

        #expect(guestInformation.displayName == "劉 康")
        #expect(guestInformation.fullName == "劉康")
    }
}
