//
//  MockDragonAwardsData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/20/25.
//

import Foundation

public struct MockDragonAwardsData {
    public static func dragonAwards(for id: String) -> [String: Any] {
        return [
            "data": [
              "commerce": [
                "__typename": "CommerceQuery",
                "order": [
                  "__typename": "CommerceOrderQuery",
                  "orderByConfirmationNumber": [
                    "__typename": "CommerceOrder",
                    "id": id,
                    "items": [
                      [
                        "__typename": "CommerceOrderItem",
                        "basicInformation": [
                          "__typename": "CommerceOrderItemBasicInformation",
                          "cancellationNumber": nil,
                          "confirmationNumber": id
                        ],
                        "id": "ODAyMzk5NzVfaXRlbQ==",
                        "nuaInformation": [
                          "__typename": "CommerceOrderItemNuaInformation",
                          "nuaRequestStatus": [
                            "__typename": "NuaRequestStatus",
                            "nuaTokensAttached": nil,
                            "requestDate": nil,
                            "roomTypes": nil,
                            "status": nil
                          ],
                          "nuaEligibilityStatus": [
                            "__typename": "NuaEligibilityStatusConnection",
                            "eligibleForNuaUpgrade": false,
                            "nuaTokensRequired": nil,
                            "edges": []
                          ],
                          "confirmationNumber": id
                        ]
                      ]
                    ]
                  ]
                ]
              ]
            ]
          ]
    }
}
