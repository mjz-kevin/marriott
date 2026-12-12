//
//  MockParntershipsAndRelationships.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/19/25.
//

import Foundation

public struct MockParntershipsAndRelationships {
    public static func partnership() -> [String: Any] {
        return [
            "data": [
                "loyaltyInformation": [
                    "customerId": "1E60721573B1351793B39DE33035BB274.U1",
                    "__typename": "LoyaltyInformation",
                    "programPartners": [
                        "links": [
                            [
                                "rel": "consumers",
                                "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/1E60721573B1351793B39DE33035BB274.U1",
                                "__typename": "ProgramPartnerLink"
                            ]
                        ],
                        "coBrands": [],
                        "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/1E60721573B1351793B39DE33035BB274.U1/program-partners",
                        "airlines": [],
                        "__typename": "ProgramPartners",
                        "relationshipList": [
                            "__typename": "ProgramPartnerRelationshipList",
                            "relationships": [
                                [
                                    "relationshipId": "deb4bdd1-e140-4a49-8b3a-5895f264e93a.UBER",
                                    "attributes": nil,
                                    "relationshipType": [
                                        "lookup": "https://apigw.foundational-akana-test1.tst.cld.marriott.com/v3/lookups/relationship-types",
                                        "code": "UBER",
                                        "__typename": "ProgramPartnerRelationshipType"
                                    ],
                                    "relatedEntityId": "e22d7ea0-6571-472b-b60a-91e25db42714",
                                    "__typename": "ProgramPartnerRelationship"
                                ]
                            ]
                        ],
                        "id": "1E60721573B1351793B39DE33035BB274.U1.program-partners",
                        "associations": [
                            [
                                "__typename": "ProgramPartnerAssociation",
                                "association": [
                                    "__typename": "Association",
                                    "description": "AMBASSADOR",
                                    "code": "AM",
                                    "codeType": nil
                                ]
                            ]
                        ]
                    ]
                ]
            ]
        ]
    }
}
