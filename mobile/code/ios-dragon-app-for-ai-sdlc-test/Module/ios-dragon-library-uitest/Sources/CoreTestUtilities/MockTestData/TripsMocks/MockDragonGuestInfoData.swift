//
//  MockDragonGuestInfoData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/20/25.
//

import Foundation

public struct MockDragonGuestInfoData {
    public static func inStay() -> [String: Any] {
        return [
            "data": [
                "commerce": [
                    "__typename": "CommerceQuery",
                    "order": [
                        "__typename": "CommerceOrderQuery",
                        "orderByConfirmationNumber": [
                            "__typename": "CommerceOrder",
                            "id": "80131968",
                            "items": [
                                [
                                    "__typename": "CommerceOrderItem",
                                    "basicInformation": [
                                        "__typename": "CommerceOrderItemBasicInformation",
                                        "cancellationNumber": nil,
                                        "confirmationNumber": "80131968"
                                    ],
                                    "id": "ODAyMTczMzFfaXRlbQ==",
                                    "guestList": [
                                        "__typename": "CommerceOrderGuestList",
                                        "primaryGuest": [
                                            "__typename": "CommerceGuestInfo",
                                            "id": "",
                                            "isPrimary": true,
                                            "rewardsNumber": "523301614",
                                            "addresses": [
                                                [
                                                    "__typename": "CommerceGuestAddress",
                                                    "typeCode": "H",
                                                    "typeEnum": "HOME",
                                                    "isPrimary": true,
                                                    "line1": "12 13TH STREET",
                                                    "line2": nil,
                                                    "companyName": nil,
                                                    "city": "NEW YORK",
                                                    "stateProvinceCode": "NY",
                                                    "postalCode": "12360",
                                                    "countryCode": "US"
                                                ]
                                            ],
                                            "emails": [
                                                [
                                                    "__typename": "CommerceGuestEmail",
                                                    "address": "LILIANNA_Y@YOPMAIL.COM",
                                                    "isPrimary": nil,
                                                    "format": nil
                                                ]
                                            ],
                                            "name": [
                                                "__typename": "CommerceGuestName",
                                                "title": nil,
                                                "titleText": nil,
                                                "givenName": "LILIANNA",
                                                "surname": "YU"
                                            ],
                                            "phones": [
                                                [
                                                    "__typename": "CommerceGuestPhone",
                                                    "number": [
                                                        "__typename": "PhoneNumber",
                                                        "countryCode": nil,
                                                        "original": "0001-4535347686",
                                                        "international": nil,
                                                        "national": nil,
                                                        "display": nil,
                                                        "areaCityCode": nil,
                                                        "extension": nil,
                                                        "number": "0001-4535347686"
                                                    ],
                                                    "typeCode": "MT",
                                                    "typeEnum": "MOBILE"
                                                ]
                                            ]
                                        ],
                                        "additionalGuests": [],
                                        "rewardsNumber": "523301614"
                                    ],
                                    "guestCount": [
                                        "__typename": "CommerceGuestCount",
                                        "childAges": [],
                                        "numberInParty": 1,
                                        "numberOfAdults": 1,
                                        "numberOfChildren": 0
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
