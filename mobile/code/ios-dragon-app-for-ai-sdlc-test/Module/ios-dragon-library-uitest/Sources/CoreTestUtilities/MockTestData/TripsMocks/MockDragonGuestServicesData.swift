//
//  MockDragonGuestServicesData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/20/25.
//

import Foundation

public struct MockDragonGuestServicesData {
    
    public static func services(_ id: String) -> [String: Any] {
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
                                        "__typename":
                                            "CommerceOrderItemBasicInformation",
                                        "cancellationNumber": nil,
                                        "confirmationNumber": id,
                                    ],
                                    "id": "ODAxODkyNzVfaXRlbQ==",
                                    "productType": [
                                        "__typename":
                                            "CommerceOrderItemProductTypeHotelRoom",
                                        "hotelOperations": [
                                            "__typename":
                                                "CommerceOrderItemProductHotelOps",
                                            "stay": [
                                                "__typename": "HotelOpsStay",
                                                "stayPropertyFeatures": [
                                                    [
                                                        "__typename":
                                                            "HotelOpsStayPropertyFeature",
                                                        "guestServices": [
                                                            "__typename":
                                                                "HotelOpsServiceConnection",
                                                            "edges": [
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "BATH_TOWEL",
                                                                        "description": "浴巾",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "TOWELS",
                                                                            "description": "毛巾"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "BATH_MAT",
                                                                        "description": "浴室防滑垫",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "TOWELS",
                                                                            "description": "毛巾"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 1
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "FEATHER_PILLOW",
                                                                        "description": "羽绒枕",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BEDDING_AND_PILLOWS",
                                                                            "description": "床上用品和枕头"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "BLANKET",
                                                                        "description": "毛毯",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BEDDING_AND_PILLOWS",
                                                                            "description": "床上用品和枕头"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "SHEET_SET",
                                                                        "description": "床单套件",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BEDDING_AND_PILLOWS",
                                                                            "description": "床上用品和枕头"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "SOAP",
                                                                        "description": "香皂",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BATH_AMENITIES",
                                                                            "description": "卫浴用品"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "SHAMPOO",
                                                                        "description": "洗发水",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BATH_AMENITIES",
                                                                            "description": "卫浴用品"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "CONDITIONER",
                                                                        "description": "护发素",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "BATH_AMENITIES",
                                                                            "description": "卫浴用品"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 3
                                                                    ]
                                                                ],
                                                                [
                                                                    "__typename": "HotelOpsServiceEdge",
                                                                    "node": [
                                                                        "__typename": "HotelOpsService",
                                                                        "code": "CHAT_WITH_US",
                                                                        "description": "其他",
                                                                        "category": [
                                                                            "__typename": "HotelOpsServiceCategoryDetail",
                                                                            "code": "CHAT_WITH_US",
                                                                            "description": "与我们交谈"
                                                                        ],
                                                                        "isGuestVisible": true,
                                                                        "isDueDateAllowed": false,
                                                                        "isRequestNoteRequired": false,
                                                                        "minCount": 1,
                                                                        "maxCount": 1
                                                                    ]
                                                                ]
                                                            ],
                                                            "total": 9,
                                                        ],
                                                    ]
                                                ],
                                                "serviceRequests": [
                                                    "__typename": "HotelOpsActiveStayServiceRequestConnection",
                                                    "total": 0,
                                                    "edges": [],
                                                ],
                                                "eligibilityInfo": [
                                                    "__typename": "HotelOpsEligibilityInfo",
                                                    "isServiceRequestEnabled": true,
                                                ],
                                            ],
                                        ],
                                    ],
                                ]
                            ],
                        ],
                    ],
                ]
            ]
        ]
    }
}
