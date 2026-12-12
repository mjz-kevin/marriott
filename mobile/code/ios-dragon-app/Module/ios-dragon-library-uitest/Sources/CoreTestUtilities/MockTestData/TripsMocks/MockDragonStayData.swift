//
//  MockDragonStayData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 10/6/25.
//

import Foundation

public struct MockDragonStayData {
    public static func checkOutEligble() -> [String: Any] {
        return [
            "data": [
                "commerce": [
                    "__typename": "CommerceQuery",
                    "order": [
                        "__typename": "CommerceOrderQuery",
                        "orderByConfirmationNumber": [
                            "__typename": "CommerceOrder",
                            "id": "80130087",
                            "items": [
                                [
                                    "__typename": "CommerceOrderItem",
                                    "basicInformation": [
                                        "__typename":
                                            "CommerceOrderItemBasicInformation",
                                        "cancellationNumber": nil,
                                        "confirmationNumber": "80130087",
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
                                                "id":
                                                    "ODAxODkyNzVfaXRlbQ==.stay",
                                                "stayStatus": [
                                                    "__typename":
                                                        "HotelOpsStayStatus",
                                                    "status":
                                                        "CHECK_OUT_ELIGIBLE",
                                                    "hasGuestSkippedTheDesk":
                                                        false,
                                                    "skipTheDeskStatus": nil,
                                                    "reservationStatus": nil,
                                                    "guestValidations": nil,
                                                ],
                                                "checkIn": [
                                                    "__typename":
                                                        "HotelOpsCheckIn",
                                                    "estimatedArrivalDate": nil,
                                                    "estimatedArrivalTime":
                                                        "15:00:00",
                                                    "isLateCheckOutRequested":
                                                        false,
                                                    "lateCheckOutTime": nil,
                                                    "isLateCheckOutConfirmed":
                                                        false,
                                                ],
                                                "checkOut": [
                                                    "__typename":
                                                        "HotelOpsCheckOut",
                                                    "departureTime": "24:00:00",
                                                    "email": nil,
                                                ],
                                                "digitalKeyInfo": [
                                                    "__typename":
                                                        "HotelOpsDigitalKeyInfo",
                                                    "keyStatus": "ELIGIBLE",
                                                    "vendor": "KABA",
                                                    "version": nil,
                                                ],
                                                "digitalRooms": [],
                                                "parkingOption": nil,
                                                "houseKeeping": nil,
                                                "digitalGuestServiceDevice":
                                                    nil,
                                                "notificationPreferenceType":
                                                    "EMAIL",
                                                "requestedBy":
                                                    "bWFycmlvdHRfaW9zOiw4MDE4OTI3NSxHRU9SR0UsUCwyMDI1LTEwLTAzLDIwMjUtMTAtMDNUMjE6NDc6MDha",
                                                "currencyOption": nil,
                                                "communication": [
                                                    "__typename":
                                                        "HotelOpsStayCommunication",
                                                    "emails": [
                                                        [
                                                            "__typename":
                                                                "HotelOpsStayEmail",
                                                            "address":
                                                                "PG13@MAILINATOR.COM",
                                                            "isTermsAndConditionsAccepted":
                                                                true,
                                                        ]
                                                    ],
                                                    "phones": [],
                                                ],
                                                "eligibilityInfo": [
                                                    "__typename":
                                                        "HotelOpsEligibilityInfo",
                                                    "isCurrencyChangeAllowed":
                                                        true,
                                                    "isHouseKeepingServiceOffered":
                                                        false,
                                                    "isParkingOfferedAtProperty":
                                                        true,
                                                    "isCheckOutEligible": false,
                                                    "isDeviceRegistered": false,
                                                    "canRequestDigitalKey":
                                                        true,
                                                    "isMobileDiningEnabled":
                                                        true,
                                                    "isServiceRequestEnabled":
                                                        true,
                                                ],
                                                "stayPropertyFeatures": [
                                                    [
                                                        "__typename":
                                                            "HotelOpsStayPropertyFeature",
                                                        "currencyOptions": [
                                                            [
                                                                "__typename":
                                                                    "HotelOpsCurrencyOption",
                                                                "code": "LOC",
                                                                "description":
                                                                    "Local Currency",
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "HotelOpsCurrencyOption",
                                                                "code": "HOM",
                                                                "description":
                                                                    "Home Currency",
                                                            ],
                                                        ],
                                                        "parkingOptions": [
                                                            [
                                                                "__typename":
                                                                    "HotelOpsParkingOption",
                                                                "code": "9",
                                                                "location":
                                                                    "Valet Parking",
                                                                "description":
                                                                    "Valet Parking",
                                                                "price":
                                                                    "$5.00",
                                                                "isSelected":
                                                                    false,
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "HotelOpsParkingOption",
                                                                "code": "741",
                                                                "location":
                                                                    "Test",
                                                                "description":
                                                                    "CustomParking",
                                                                "price": "89",
                                                                "isSelected":
                                                                    false,
                                                            ],
                                                        ],
                                                        "cmsInfo": [
                                                            "__typename":
                                                                "HotelOpsStayCmsInfo",
                                                            "isChatEnabled":
                                                                true,
                                                            "cmsVendor":
                                                                "Salesforce",
                                                        ],
                                                        "pmsInfo": [
                                                            "__typename":
                                                                "HotelOpsStayPmsInfo",
                                                            "isPropertyMigrated":
                                                                false,
                                                            "pms": "FSPMS",
                                                        ],
                                                    ]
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
                                        "__typename":
                                            "CommerceOrderItemBasicInformation",
                                        "cancellationNumber": nil,
                                        "confirmationNumber": "80131968",
                                    ],
                                    "id": "ODAyMTczMzFfaXRlbQ==",
                                    "productType": [
                                        "__typename":
                                            "CommerceOrderItemProductTypeHotelRoom",
                                        "hotelOperations": [
                                            "__typename":
                                                "CommerceOrderItemProductHotelOps",
                                            "stay": [
                                                "__typename": "HotelOpsStay",
                                                "id":
                                                    "ODAyMTczMzFfaXRlbQ==.stay",
                                                "stayStatus": [
                                                    "__typename":
                                                        "HotelOpsStayStatus",
                                                    "status": "NONE",
                                                    "hasGuestSkippedTheDesk":
                                                        false,
                                                    "skipTheDeskStatus": nil,
                                                    "reservationStatus":
                                                        "PRE_ARRIVAL",
                                                    "guestValidations": nil,
                                                ],
                                                "checkIn": [
                                                    "__typename":
                                                        "HotelOpsCheckIn",
                                                    "estimatedArrivalDate": nil,
                                                    "estimatedArrivalTime":
                                                        "15:00:00",
                                                    "isLateCheckOutRequested":
                                                        true,
                                                    "lateCheckOutTime":
                                                        "12:00:00",
                                                    "isLateCheckOutConfirmed":
                                                        false,
                                                ],
                                                "checkOut": [
                                                    "__typename":
                                                        "HotelOpsCheckOut",
                                                    "departureTime": nil,
                                                    "email": nil,
                                                ],
                                                "digitalKeyInfo": [
                                                    "__typename":
                                                        "HotelOpsDigitalKeyInfo",
                                                    "keyStatus": "ELIGIBLE",
                                                    "vendor": "KABA",
                                                    "version": nil,
                                                ],
                                                "digitalRooms": [],
                                                "parkingOption": nil,
                                                "houseKeeping": [
                                                    "__typename":
                                                        "HotelOpsHouseKeeping",
                                                    "optionSelected": "HA",
                                                    "serviceLevel":
                                                        "NO_SERVICE",
                                                    "frequency": nil,
                                                    "source": "CI",
                                                    "isModifiable": nil,
                                                    "plan": nil,
                                                ],
                                                "digitalGuestServiceDevice":
                                                    nil,
                                                "notificationPreferenceType":
                                                    "EMAIL",
                                                "requestedBy":
                                                    "bWFycmlvdHRfaW9zOiw4MDIxNzMzMSxZVSxMSUxJQU5OQSwyMDI1LTEwLTA3LDIwMjUtMTAtMDlUMTM6NDM6NTFa",
                                                "currencyOption": nil,
                                                "communication": [
                                                    "__typename":
                                                        "HotelOpsStayCommunication",
                                                    "emails": [
                                                        [
                                                            "__typename":
                                                                "HotelOpsStayEmail",
                                                            "address":
                                                                "LILIANNA_Y@YOPMAIL.COM",
                                                            "isTermsAndConditionsAccepted":
                                                                true,
                                                        ]
                                                    ],
                                                    "phones": [],
                                                ],
                                                "eligibilityInfo": [
                                                    "__typename":
                                                        "HotelOpsEligibilityInfo",
                                                    "isCurrencyChangeAllowed":
                                                        false,
                                                    "isHouseKeepingServiceOffered":
                                                        true,
                                                    "isParkingOfferedAtProperty":
                                                        false,
                                                    "isCheckOutEligible": false,
                                                    "isDeviceRegistered": false,
                                                    "canRequestDigitalKey":
                                                        true,
                                                    "isMobileDiningEnabled":
                                                        true,
                                                    "isServiceRequestEnabled":
                                                        true,
                                                ],
                                                "stayPropertyFeatures": [
                                                    [
                                                        "__typename":
                                                            "HotelOpsStayPropertyFeature",
                                                        "currencyOptions": [
                                                            [
                                                                "__typename":
                                                                    "HotelOpsCurrencyOption",
                                                                "code": "LOC",
                                                                "description":
                                                                    "Local Currency",
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "HotelOpsCurrencyOption",
                                                                "code": "HOM",
                                                                "description":
                                                                    "Home Currency",
                                                            ],
                                                        ],
                                                        "parkingOptions": [],
                                                        "cmsInfo": [
                                                            "__typename":
                                                                "HotelOpsStayCmsInfo",
                                                            "isChatEnabled":
                                                                true,
                                                            "cmsVendor":
                                                                "Salesforce",
                                                        ],
                                                        "pmsInfo": [
                                                            "__typename":
                                                                "HotelOpsStayPmsInfo",
                                                            "isPropertyMigrated":
                                                                false,
                                                            "pms": "FSPMS",
                                                        ],
                                                    ]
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
    
    public static func dayOf() -> [String: Any] {
        return [
            "data": [
                "commerce": [
                    "__typename": "CommerceQuery",
                    "order": [
                        "__typename": "CommerceOrderQuery",
                        "orderByConfirmationNumber": [
                            "__typename": "CommerceOrder",
                            "id": "80131135",
                            "items": [
                                [
                                    "__typename": "CommerceOrderItem",
                                    "basicInformation": [
                                        "__typename": "CommerceOrderItemBasicInformation",
                                        "cancellationNumber": nil,
                                        "confirmationNumber": "80131135"
                                    ],
                                    "id": "ODAxMDM4MjBfaXRlbQ==",
                                    "productType": [
                                        "__typename": "CommerceOrderItemProductTypeHotelRoom",
                                        "hotelOperations": [
                                            "__typename": "CommerceOrderItemProductHotelOps",
                                            "stay": [
                                                "__typename": "HotelOpsStay",
                                                "id": "ODAxMDM4MjBfaXRlbQ==.stay",
                                                "stayStatus": [
                                                    "__typename": "HotelOpsStayStatus",
                                                    "status": "CHECK_IN_ELIGIBLE",
                                                    "hasGuestSkippedTheDesk": false,
                                                    "skipTheDeskStatus": nil,
                                                    "reservationStatus": "PRE_ARRIVAL",
                                                    "guestValidations": nil
                                                ],
                                                "checkIn": [
                                                    "__typename": "HotelOpsCheckIn",
                                                    "estimatedArrivalDate": nil,
                                                    "estimatedArrivalTime": "16:00:00",
                                                    "isLateCheckOutRequested": true,
                                                    "lateCheckOutTime": "13:00:00",
                                                    "isLateCheckOutConfirmed": false
                                                ],
                                                "checkOut": [
                                                    "__typename": "HotelOpsCheckOut",
                                                    "departureTime": nil,
                                                    "email": nil
                                                ],
                                                "digitalKeyInfo": [
                                                    "__typename": "HotelOpsDigitalKeyInfo",
                                                    "keyStatus": "ELIGIBLE",
                                                    "vendor": "VING",
                                                    "version": nil
                                                ],
                                                "digitalRooms": [],
                                                "parkingOption": nil,
                                                "houseKeeping": [
                                                    "__typename": "HotelOpsHouseKeeping",
                                                    "optionSelected": "HA",
                                                    "serviceLevel": "REFRESH",
                                                    "frequency": "Daily",
                                                    "source": "CI",
                                                    "isModifiable": nil,
                                                    "plan": nil
                                                ],
                                                "digitalGuestServiceDevice": nil,
                                                "notificationPreferenceType": "EMAIL",
                                                "requestedBy": "bWFycmlvdHRfaW9zOiw4MDEwMzgyMCxZVSxMSUxJQU5OQSwyMDI1LTEwLTA4LDIwMjUtMTAtMTBUMTM6Mzc6NDRa",
                                                "currencyOption": [
                                                    "__typename": "HotelOpsCurrencyOption",
                                                    "code": "LOC",
                                                    "description": "当地货币"
                                                ],
                                                "communication": [
                                                    "__typename": "HotelOpsStayCommunication",
                                                    "emails": [
                                                        [
                                                            "__typename": "HotelOpsStayEmail",
                                                            "address": "LILIANNA_Y@YOPMAIL.COM",
                                                            "isTermsAndConditionsAccepted": true
                                                        ]
                                                    ],
                                                    "phones": []
                                                ],
                                                "eligibilityInfo": [
                                                    "__typename": "HotelOpsEligibilityInfo",
                                                    "isCurrencyChangeAllowed": true,
                                                    "isHouseKeepingServiceOffered": true,
                                                    "isParkingOfferedAtProperty": false,
                                                    "isCheckOutEligible": true,
                                                    "isDeviceRegistered": false,
                                                    "canRequestDigitalKey": true,
                                                    "isMobileDiningEnabled": false,
                                                    "isServiceRequestEnabled": true
                                                ],
                                                "stayPropertyFeatures": [
                                                    [
                                                        "__typename": "HotelOpsStayPropertyFeature",
                                                        "currencyOptions": [
                                                            [
                                                                "__typename": "HotelOpsCurrencyOption",
                                                                "code": "LOC",
                                                                "description": "Local Currency"
                                                            ],
                                                            [
                                                                "__typename": "HotelOpsCurrencyOption",
                                                                "code": "EUR",
                                                                "description": "欧洲货币"
                                                            ]
                                                        ],
                                                        "parkingOptions": [],
                                                        "cmsInfo": [
                                                            "__typename": "HotelOpsStayCmsInfo",
                                                            "isChatEnabled": false,
                                                            "cmsVendor": "Salesforce"
                                                        ],
                                                        "pmsInfo": [
                                                            "__typename": "HotelOpsStayPmsInfo",
                                                            "isPropertyMigrated": false,
                                                            "pms": "LS"
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ]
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
