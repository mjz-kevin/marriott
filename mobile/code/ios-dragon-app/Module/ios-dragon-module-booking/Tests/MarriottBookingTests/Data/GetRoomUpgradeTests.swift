//
//  GetRoomUpgradeTests.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/9/12.
//

import Testing
@testable import MarriottBooking
import UXL

struct GetRoomUpgradeTests {
    @Test
    func getRoomUpgrade() async throws {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = UXLCredentialManager()
        let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
        let query = BookingUXLGraph.IOSChinaGetRoomUpgradeQuery(orderId: "80027123",
                                                              membersOnly: false,
                                                              limit: 5,
                                                              offset: 0,
                                                              sort: .some(.init(rateAmountMode: .case(.averageNightlyRatePerUnit), direction: .case(.asc))))
        let result = try await apolloService.fetch(query: query)

        print(result)
    }
}
