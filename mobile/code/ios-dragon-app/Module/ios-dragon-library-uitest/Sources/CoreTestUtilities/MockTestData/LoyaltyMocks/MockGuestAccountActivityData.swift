//
//  MockGuestAccountActivityData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/19/25.
//

import Foundation

public struct MockGuestAccountActivityData {
    
    private static func formattedDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }
    
    public static func eliteUser(with date1: TripTestDates, date2: TripTestDates) -> [String: Any] {
        let hotelStayDate1 = date1.endDate(duration: 86400)
        let hotelStayDate2 = date1.startDate()
        
        let rewardDate = date2.endDate(duration: 86400)
        let bonuseDate = date2.startDate()
                
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "id": "D0ECA93A97A4F41EEB3D036DCDE8EEBC5.U1",
                    "loyaltyInformation": [
                        "__typename": "LoyaltyInformation",
                        "rewards": [
                            "__typename": "Rewards",
                            "currentPointBalance": 288695
                        ],
                        "accountActivity": [
                            "__typename": "LoyaltyAccountActivityConnection",
                            "pageInfo": nil,
                            "edges": [
                                [
                                    "__typename": "LoyaltyAccountActivityEdge",
                                    "node": [
                                        "__typename": "LoyaltyAccountActivity",
                                        "postDate": formattedDate(hotelStayDate1),
                                        "startDate": formattedDate(hotelStayDate2),
                                        "endDate": formattedDate(hotelStayDate1),
                                        "description": "CY MONTREAL AIRPORT",
                                        "type": [
                                            "__typename": "Lookup",
                                            "code": "STAY",
                                            "description": "Hotel Stay"
                                        ],
                                        "properties": [
                                            [
                                                "__typename": "Hotel",
                                                "id": "YULAP",
                                                "basicInformation": [
                                                    "__typename": "HotelBasicInformation",
                                                    "name": "Courtyard Montreal Airport",
                                                    "brand": [
                                                        "__typename": "Brand",
                                                        "code": nil
                                                    ]
                                                ],
                                                "contactInformation": [
                                                    "__typename": "PropertyContactInformation",
                                                    "address": [
                                                        "__typename": "PropertyAddress",
                                                        "city": "Montreal",
                                                        "country": [
                                                            "__typename": "Lookup",
                                                            "code": "CA",
                                                            "description": "Canada"
                                                        ],
                                                        "line1": "7000 Place Robert-Joncas",
                                                        "postalCode": "H4M 2Z5",
                                                        "stateProvince": [
                                                            "__typename": "Lookup",
                                                            "code": "QC",
                                                            "description": "Quebec"
                                                        ]
                                                    ],
                                                    "contactNumbers": [
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+18883395339"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "reservation",
                                                                "description": "Reservation"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143392788"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "fax",
                                                                "description": "Fax"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395333"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "phone",
                                                                "description": "Phone"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395606"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "sales fax",
                                                                "description": "Sales Fax"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395425"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "sales",
                                                                "description": "Sales Phone"
                                                            ]
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ],
                                        "actions": [
                                            [
                                                "__typename": "LoyaltyAccountAction",
                                                "type": [
                                                    "__typename": "Lookup",
                                                    "code": "canceled",
                                                    "description": "Canceled"
                                                ],
                                                "actionDate": formattedDate(hotelStayDate1),
                                                "totalEarning": 10839
                                            ]
                                        ],
                                        "partner": nil,
                                        "baseEarning": 7226,
                                        "eliteEarning": 3613,
                                        "extraEarning": 0,
                                        "totalEarning": 10839,
                                        "isQualifyingActivity": true,
                                        "currency": [
                                            "__typename": "Lookup",
                                            "code": "HP",
                                            "description": "points"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyAccountActivityEdge",
                                    "node": [
                                        "__typename": "LoyaltyAccountActivity",
                                        "postDate": formattedDate(hotelStayDate2),
                                        "startDate": formattedDate(hotelStayDate2),
                                        "endDate": formattedDate(hotelStayDate2),
                                        "description": "CY MONTREAL AIRPORT",
                                        "type": [
                                            "__typename": "Lookup",
                                            "code": "STAY",
                                            "description": "Hotel Stay"
                                        ],
                                        "properties": [
                                            [
                                                "__typename": "Hotel",
                                                "id": "YULAP",
                                                "basicInformation": [
                                                    "__typename": "HotelBasicInformation",
                                                    "name": "Courtyard Montreal Airport",
                                                    "brand": [
                                                        "__typename": "Brand",
                                                        "code": nil
                                                    ]
                                                ],
                                                "contactInformation": [
                                                    "__typename": "PropertyContactInformation",
                                                    "address": [
                                                        "__typename": "PropertyAddress",
                                                        "city": "Montreal",
                                                        "country": [
                                                            "__typename": "Lookup",
                                                            "code": "CA",
                                                            "description": "Canada"
                                                        ],
                                                        "line1": "7000 Place Robert-Joncas",
                                                        "postalCode": "H4M 2Z5",
                                                        "stateProvince": [
                                                            "__typename": "Lookup",
                                                            "code": "QC",
                                                            "description": "Quebec"
                                                        ]
                                                    ],
                                                    "contactNumbers": [
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+18883395339"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "reservation",
                                                                "description": "Reservation"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143392788"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "fax",
                                                                "description": "Fax"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395333"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "phone",
                                                                "description": "Phone"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395606"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "sales fax",
                                                                "description": "Sales Fax"
                                                            ]
                                                        ],
                                                        [
                                                            "__typename": "ContactNumber",
                                                            "phoneNumber": [
                                                                "__typename": "PhoneNumber",
                                                                "original": "+15143395425"
                                                            ],
                                                            "type": [
                                                                "__typename": "Lookup",
                                                                "code": "sales",
                                                                "description": "Sales Phone"
                                                            ]
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ],
                                        "actions": [
                                            [
                                                "__typename": "LoyaltyAccountAction",
                                                "type": [
                                                    "__typename": "Lookup",
                                                    "code": "canceled",
                                                    "description": "Canceled"
                                                ],
                                                "actionDate": formattedDate(hotelStayDate2),
                                                "totalEarning": 5243
                                            ]
                                        ],
                                        "partner": nil,
                                        "baseEarning": 3495,
                                        "eliteEarning": 1748,
                                        "extraEarning": 0,
                                        "totalEarning": 5243,
                                        "isQualifyingActivity": true,
                                        "currency": [
                                            "__typename": "Lookup",
                                            "code": "HP",
                                            "description": "points"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyAccountActivityEdge",
                                    "node": [
                                        "__typename": "LoyaltyAccountActivity",
                                        "postDate": formattedDate(rewardDate),
                                        "startDate": formattedDate(rewardDate),
                                        "endDate": nil,
                                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                                        "type": [
                                            "__typename": "Lookup",
                                            "code": "RWD EVENT",
                                            "description": "Rewards"
                                        ],
                                        "properties": [],
                                        "actions": [
                                            [
                                                "__typename": "LoyaltyAccountAction",
                                                "type": [
                                                    "__typename": "Lookup",
                                                    "code": "canceled",
                                                    "description": "Canceled"
                                                ],
                                                "actionDate": formattedDate(rewardDate),
                                                "totalEarning": 0
                                            ]
                                        ],
                                        "partner": nil,
                                        "baseEarning": 0,
                                        "eliteEarning": 0,
                                        "extraEarning": 0,
                                        "totalEarning": 0,
                                        "isQualifyingActivity": false,
                                        "currency": [
                                            "__typename": "Lookup",
                                            "code": "HP",
                                            "description": "points"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyAccountActivityEdge",
                                    "node": [
                                        "__typename": "LoyaltyAccountActivity",
                                        "postDate": formattedDate(bonuseDate),
                                        "startDate": formattedDate(bonuseDate),
                                        "endDate": nil,
                                        "description": "ADJUSTMENT - POSITIVE",
                                        "type": [
                                            "__typename": "Lookup",
                                            "code": "BONUS",
                                            "description": "Bonus"
                                        ],
                                        "properties": [],
                                        "actions": [
                                            [
                                                "__typename": "LoyaltyAccountAction",
                                                "type": [
                                                    "__typename": "Lookup",
                                                    "code": "canceled",
                                                    "description": "Canceled"
                                                ],
                                                "actionDate": formattedDate(bonuseDate),
                                                "totalEarning": 250000
                                            ]
                                        ],
                                        "partner": nil,
                                        "baseEarning": 0,
                                        "eliteEarning": 0,
                                        "extraEarning": 250000,
                                        "totalEarning": 250000,
                                        "isQualifyingActivity": false,
                                        "currency": [
                                            "__typename": "Lookup",
                                            "code": "HP",
                                            "description": "points"
                                        ]
                                    ]
                                ]
                            ],
                            "total": 4
                        ],
                        "rewardsSummary": [
                            "__typename": "RewardsSummary",
                            "monthly": [
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-05-01",
                                    "endDate": "2025-05-16",
                                    "pointsEarned": 16082,
                                    "previousPointsBalance": 272613,
                                    "endingPointsBalance": 288695
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-04-01",
                                    "endDate": "2025-04-30",
                                    "pointsEarned": 10307,
                                    "previousPointsBalance": 262306,
                                    "endingPointsBalance": 272613
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-03-01",
                                    "endDate": "2025-03-31",
                                    "pointsEarned": 250000,
                                    "previousPointsBalance": 12306,
                                    "endingPointsBalance": 262306
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-02-01",
                                    "endDate": "2025-02-28",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 12306,
                                    "endingPointsBalance": 12306
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-01-01",
                                    "endDate": "2025-01-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 12306,
                                    "endingPointsBalance": 12306
                                ]
                            ],
                            "yearly": [
                                [
                                    "__typename": "RewardYearlySummary",
                                    "totalNights": 4
                                ]
                            ]
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func user() -> [String: Any] {
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                    "loyaltyInformation": [
                        "__typename": "LoyaltyInformation",
                        "rewards": [
                            "__typename": "Rewards",
                            "currentPointBalance": 0
                        ],
                        "accountActivity": [
                            "__typename": "LoyaltyAccountActivityConnection",
                            "pageInfo": nil,
                            "edges": [],
                            "total": 0
                        ],
                        "rewardsSummary": [
                            "__typename": "RewardsSummary",
                            "monthly": [
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-06-01",
                                    "endDate": "2025-06-04",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-05-01",
                                    "endDate": "2025-05-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-04-01",
                                    "endDate": "2025-04-30",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-03-01",
                                    "endDate": "2025-03-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-02-01",
                                    "endDate": "2025-02-28",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2025-01-01",
                                    "endDate": "2025-01-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-12-01",
                                    "endDate": "2024-12-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-11-01",
                                    "endDate": "2024-11-30",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-10-01",
                                    "endDate": "2024-10-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-09-01",
                                    "endDate": "2024-09-30",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-08-01",
                                    "endDate": "2024-08-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ],
                                [
                                    "__typename": "LoyaltyMonthlyPointsBalance",
                                    "startDate": "2024-07-01",
                                    "endDate": "2024-07-31",
                                    "pointsEarned": 0,
                                    "previousPointsBalance": 0,
                                    "endingPointsBalance": 0
                                ]
                            ],
                            "yearly": [
                                [
                                    "__typename": "RewardYearlySummary",
                                    "totalNights": 0
                                ]
                            ]
                        ]
                    ]
                ]
            ]
        ]        
    }
}
