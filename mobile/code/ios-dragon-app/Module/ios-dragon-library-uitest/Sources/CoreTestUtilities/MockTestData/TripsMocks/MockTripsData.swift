//
//  MockTripsData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/13/25.
//

import Foundation

public struct MockTripsData {

    public static func mockDragonTripData(
        orderScenario: CommerceOrderScenario
    ) -> [String: Any] {
        let orders = orderScenario.buildOrdersByStatus()

        return [
            "data": [
                "loyaltyInformation": [
                    "__typename": "LoyaltyInformation",
                    "nightlyUpgradeAwards": [
                        "__typename": "NightlyUpgradeAwards",
                        "available": [
                            "__typename": "NightlyUpgradeAward",
                            "count": 10,
                            "details": [
                                [
                                    "__typename": "NightlyUpgradeAwardDetail",
                                    "count": 10,
                                    "expirationDate": "2025-12-31",
                                    "issueDate": "2024-10-30"
                                ]
                            ]
                        ],
                        "expired": [
                            "__typename": "NightlyUpgradeAward",
                            "count": 0,
                            "details": []
                        ],
                        "forfeit": 0,
                        "guaranteed": 0,
                        "requested": 0,
                        "total": 10,
                        "used": 0
                    ],
                    "accountActivity": nil
                ],
                "customer": [
                    "__typename": "Customer",
                    "loyaltyInformation": [
                        "__typename": "LoyaltyInformation",
                        "accountActivity": nil
                    ],
                    "ordersByStatus": orders,
                ],
            ]
        ]
    }
}
