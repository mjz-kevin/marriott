//
//  MockDragonOrderByFactorData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/20/25.
//

import Foundation

public struct MockDragonOrderByFactorData {
    private static func formattedDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }
    
    public static func findReservationError() -> [String: Any] {
        return [
            "data": [
                "commerce": [
                    "__typename": "CommerceQuery",
                    "order": [
                        "__typename": "CommerceOrderQuery",
                        "orderByFactor": [
                            "__typename": "NotFoundError",
                            "code": "NOT_FOUND",
                            "errors": [
                                [
                                    "__typename": "ResponseStatusError",
                                    "code": "ORD-SYS-9009",
                                    "message":
                                        "Order details not found for given input: confirmationNumber=12345678, firstName=A, lastName=B, arrivalDate=2025-09-18",
                                    "devMessage":
                                        "Order details not found for given input: confirmationNumber=12345678, firstName=A, lastName=B, arrivalDate=2025-09-18",
                                ]
                            ],
                            "httpStatus": 404,
                            "warnings": nil,
                            "messages": [],
                        ],
                    ],
                ]
            ]
        ]
    }

    public static func findReservationSuccessful(
        id: String,
        dates: TripTestDates = .nextWeek,
        duration: Int = 2
    ) -> [String: Any] {
        
        return [
            "data": [
                "commerce": [
                    "__typename": "CommerceQuery",
                    "order": [
                        "__typename": "CommerceOrderQuery",
                        "orderByFactor": [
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
                                        "id":
                                            "ODAyOTU5NjlfaXRlbQ==.basic-information",
                                        "status": [
                                            "__typename": "Lookup",
                                            "code": "Reserved",
                                            "label": nil,
                                            "description": "预订已完成",
                                            "enumCode": nil,
                                        ],
                                        "startDate": formattedDate(
                                            dates.startDate()
                                        ),
                                        "endDate": formattedDate(
                                            dates.endDate(
                                                duration: TimeInterval(
                                                    86400 * duration
                                                )
                                            )
                                        ),
                                        "lengthOfStay": duration,
                                        "numberOfNights": duration,
                                        "isRedemption": false,
                                        "isCancellable": true,
                                        "isModifiable": true,
                                    ],
                                    "id": "ODAyOTU5NjlfaXRlbQ==",
                                    "quantity": 1,
                                    "productType": [
                                        "__typename":
                                            "CommerceOrderItemProductTypeHotelRoom",
                                        "sleepingRoomSegment": [
                                            "__typename":
                                                "CommerceOrderItemProductHotelSleepingRoomSegment",
                                            "product": [
                                                "__typename":
                                                    "CommerceOrderProductHotelRoom",
                                                "id":
                                                    "TllDTVF8UkVHQnxEQkRCfDIwMjUtMTAtMTN8MjAyNS0xMC0xNHxmZDA2YjY4ZC03M2YyLTRkYWQtOTYzMS00NWIwODQ5Y2RmYjY",
                                                "basicInformation": [
                                                    "__typename":
                                                        "CommerceOrderProductHotelRoomBasicInformation",
                                                    "name": "豪华客房",
                                                    "description": "客房, 2 张双人床",
                                                    "longDescription":
                                                        "豪华客房, 客房, 2 张双人床",
                                                    "isRedemption": false,
                                                    "endDate": "2025-10-14",
                                                    "startDate": "2025-10-13",
                                                    "lengthOfStay": 1,
                                                    "type": "dbdb",
                                                ],
                                                "rateDetails": [
                                                    [
                                                        "__typename":
                                                            "CommerceOrderProductHotelRoomRateDetails",
                                                        "awardNumber": nil,
                                                        "awardTypeCode": nil,
                                                        "description": nil,
                                                        "startDate":
                                                            "2025-10-13",
                                                        "endDate": "2025-10-14",
                                                        "id": "REGB",
                                                        "rate": [
                                                            "__typename":
                                                                "RateAmountCash",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 53400,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                        ],
                                                        "ratePlanCategory": nil,
                                                        "ratePlanType":
                                                            "24.RPT",
                                                        "ratePlanTypeDescription":
                                                            nil,
                                                    ]
                                                ],
                                                "quantity": 1,
                                                "media": [
                                                    "__typename":
                                                        "CommerceOrderProductHotelRoomMedia",
                                                    "photoGallery": [
                                                        "__typename":
                                                            "CommerceProductImageConnection",
                                                        "edges": [
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673.jpg",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/mc-nycmq-standard-dd-room-14673-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/under-review/assets/nycmq-double-guestroom-6030.jpg",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/under-review/assets/nycmq-double-guestroom-6030-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-guestroom-entertainment-6007.tif",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-guestroom-entertainment-6007-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-accessible-bathroom-5999.tif",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                nil,
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-pano.jpg",
                                                                            "wideHorizontal":
                                                                                nil,
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-wide.jpg",
                                                                            "featureHorizontal":
                                                                                nil,
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-feat.jpg",
                                                                            "classicHorizontal":
                                                                                nil,
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-clsc.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-sq.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-bathroom-6000.tif",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6000-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-bathroom-6025.tif",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-bathroom-6025-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-double-bedded-floor-plan-9365.jpg",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-pano.jpg",
                                                                            "panoramicVertical":
                                                                                nil,
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-wide.jpg",
                                                                            "wideVertical":
                                                                                nil,
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-feat.jpg",
                                                                            "featureVertical":
                                                                                nil,
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-clsc.jpg",
                                                                            "classicVertical":
                                                                                nil,
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-sq.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                            [
                                                                "__typename":
                                                                    "CommerceProductImageConnectionEdge",
                                                                "node": [
                                                                    "__typename":
                                                                        "CommerceProductImage",
                                                                    "imageSrc":
                                                                        "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365.jpg",
                                                                    "imageUrls":
                                                                        [
                                                                            "__typename":
                                                                                "ImageRendition",
                                                                            "panoramicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-pano-hor.jpg",
                                                                            "panoramicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-pano-ver.jpg",
                                                                            "wideHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-wide-hor.jpg",
                                                                            "wideVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-wide-ver.jpg",
                                                                            "featureHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-feature-hor.jpg",
                                                                            "featureVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-feature-ver.jpg",
                                                                            "classicHorizontal":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-classic-hor.jpg",
                                                                            "classicVertical":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-classic-ver.jpg",
                                                                            "standardHorizontal":
                                                                                nil,
                                                                            "standardVertical":
                                                                                nil,
                                                                            "square":
                                                                                "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/floor-plan/accommodation/assets/nycmq-double-bedded-floor-plan-9365-square.jpg",
                                                                            "deviceSmall":
                                                                                nil,
                                                                            "flex":
                                                                                nil,
                                                                        ],
                                                                    "isPrimary":
                                                                        false,
                                                                ],
                                                            ],
                                                        ],
                                                    ],
                                                ],
                                                "rate": [
                                                    "__typename":
                                                        "CommerceOrderProductHotelRoomRate",
                                                    "description": nil,
                                                    "name": "灵活退改房价",
                                                    "ratePlanCode": "REGB",
                                                    "ratePlanType": [
                                                        "__typename": "Lookup",
                                                        "code": "24.RPT",
                                                        "description": "标准房价",
                                                    ],
                                                ],
                                                "totalPricing": [
                                                    "__typename":
                                                        "CommerceOrderProductHotelRoomTotalPricing",
                                                    "feeDetails": [
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 4000,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "55.FTT",
                                                            "description":
                                                                "目的地费用",
                                                        ]
                                                    ],
                                                    "fees": [
                                                        "__typename":
                                                            "MonetaryAmount",
                                                        "amount": 4000,
                                                        "currency": "USD",
                                                        "decimalPoint": 2,
                                                    ],
                                                    "subtotal": [
                                                        "__typename":
                                                            "MonetaryAmount",
                                                        "amount": 53400,
                                                        "currency": "USD",
                                                        "decimalPoint": 2,
                                                    ],
                                                    "taxDetails": [
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 2583,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "3.FTT",
                                                            "description":
                                                                "城市税",
                                                        ],
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 150,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "18.FTT",
                                                            "description":
                                                                "会议旅游税",
                                                        ],
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 200,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "10.FTT",
                                                            "description":
                                                                "住宿税",
                                                        ],
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 3372,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "10.FTT",
                                                            "description":
                                                                "住宿税",
                                                        ],
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 2296,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "15.FTT",
                                                            "description":
                                                                "州省税",
                                                        ],
                                                        [
                                                            "__typename":
                                                                "CommerceTaxAndFeeDetail",
                                                            "amount": [
                                                                "__typename":
                                                                    "MonetaryAmount",
                                                                "amount": 215,
                                                                "currency":
                                                                    "USD",
                                                                "decimalPoint":
                                                                    2,
                                                            ],
                                                            "code": "39.FTT",
                                                            "description":
                                                                "评估执照税",
                                                        ],
                                                    ],
                                                    "taxes": [
                                                        "__typename":
                                                            "MonetaryAmount",
                                                        "amount": 8816,
                                                        "currency": "USD",
                                                        "decimalPoint": 2,
                                                    ],
                                                    "total": [
                                                        "__typename":
                                                            "MonetaryAmount",
                                                        "amount": 66216,
                                                        "currency": "USD",
                                                        "decimalPoint": 2,
                                                    ],
                                                ],
                                            ],
                                        ],
                                    ],
                                    "property": [
                                        "__typename": "Hotel",
                                        "id": "NYCMQ",
                                        "media": [
                                            "__typename": "HotelMediaContent",
                                            "primaryImage": [
                                                "__typename":
                                                    "ProductImageConnection",
                                                "edges": [
                                                    [
                                                        "__typename":
                                                            "ProductImageConnectionEdge",
                                                        "node": [
                                                            "__typename":
                                                                "ProductImage",
                                                            "id": nil,
                                                            "isPrimary": true,
                                                            "imageSrc":
                                                                "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/zh_cn/photo/unlimited/assets/nycmq-exterior-0166.jpg",
                                                            "imageUrls": [
                                                                "__typename":
                                                                    "ImageRendition",
                                                                "panoramicHorizontal":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-pano-hor.jpg",
                                                                "panoramicVertical":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-pano-ver.jpg",
                                                                "wideHorizontal":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-wide-hor.jpg",
                                                                "wideVertical":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-wide-ver.jpg",
                                                                "featureHorizontal":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-feature-hor.jpg",
                                                                "featureVertical":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-feature-ver.jpg",
                                                                "classicHorizontal":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-classic-hor.jpg",
                                                                "classicVertical":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-classic-ver.jpg",
                                                                "standardHorizontal":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-standard-hor.jpg",
                                                                "standardVertical":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-standard-ver.jpg",
                                                                "square":
                                                                    "/content/dam/marriott-renditions/dm-static-renditions/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166-square.jpg",
                                                                "deviceSmall":
                                                                    nil,
                                                                "flex": nil,
                                                            ],
                                                            "sortOrder": 1,
                                                        ],
                                                    ]
                                                ],
                                            ],
                                        ],
                                        "basicInformation": nil,
                                    ],
                                    "orderId": id,
                                    "reserverCustomerId": nil,
                                    "primaryTravelerCustomerId": nil,
                                    "guestList": [
                                        "__typename": "CommerceOrderGuestList",
                                        "primaryGuest": [
                                            "__typename": "CommerceGuestInfo",
                                            "id": "",
                                            "isPrimary": true,
                                            "rewardsNumber": nil,
                                            "addresses": [
                                                [
                                                    "__typename":
                                                        "CommerceGuestAddress",
                                                    "typeCode": "H",
                                                    "typeEnum": "HOME",
                                                    "isPrimary": true,
                                                    "line1": "123 St",
                                                    "line2": nil,
                                                    "companyName": nil,
                                                    "city": "LA",
                                                    "stateProvinceCode": "CA",
                                                    "postalCode": "90032",
                                                    "countryCode": "US",
                                                ]
                                            ],
                                            "emails": [
                                                [
                                                    "__typename":
                                                        "CommerceGuestEmail",
                                                    "address":
                                                        "PG13@MAILINATOR.COM",
                                                    "isPrimary": nil,
                                                    "format": nil,
                                                ]
                                            ],
                                            "name": [
                                                "__typename":
                                                    "CommerceGuestName",
                                                "title": nil,
                                                "titleText": nil,
                                                "givenName": "P",
                                                "surname": "G",
                                            ],
                                            "phones": [
                                                [
                                                    "__typename":
                                                        "CommerceGuestPhone",
                                                    "number": [
                                                        "__typename":
                                                            "PhoneNumber",
                                                        "countryCode": nil,
                                                        "original":
                                                            "3233334444",
                                                        "international": nil,
                                                        "national": nil,
                                                        "display": nil,
                                                        "areaCityCode": nil,
                                                        "extension": nil,
                                                        "number": "3233334444",
                                                    ],
                                                    "typeCode": "MT",
                                                    "typeEnum": "MOBILE",
                                                ]
                                            ],
                                        ],
                                        "additionalGuests": [],
                                        "rewardsNumber": nil,
                                    ],
                                    "guestCount": [
                                        "__typename": "CommerceGuestCount",
                                        "childAges": [],
                                        "numberInParty": 1,
                                        "numberOfAdults": 1,
                                        "numberOfChildren": 0,
                                    ],
                                    "paymentMethods": [
                                        [
                                            "__typename":
                                                "CommerceOrderItemPaymentMethod",
                                            "id":
                                                "a64ee2b9-550b-406c-862e-8de2259cd49a",
                                            "asPayment": false,
                                            "creditCards": [
                                                [
                                                    "__typename":
                                                        "CommercePaymentCreditCard",
                                                    "cardHolderName": "P G",
                                                    "expirationDate": [
                                                        "__typename":
                                                            "CommercePaymentCreditCardExpirationDate",
                                                        "month": 12,
                                                        "year": 2025,
                                                    ],
                                                    "lastFourDigits": "1111",
                                                    "number":
                                                        "9236099818641111",
                                                    "type": [
                                                        "__typename":
                                                            "CommercePaymentCreditCardType",
                                                        "description": "Visa",
                                                        "typeCode": "V",
                                                        "typeEnum": "VISA",
                                                    ],
                                                    "creditCardDescription":
                                                        nil,
                                                ]
                                            ],
                                            "description": nil,
                                            "endDate": formattedDate(
                                                dates.endDate(
                                                    duration: TimeInterval(
                                                        86400 * duration
                                                    )
                                                )
                                            ),
                                            "startDate": formattedDate(
                                                dates.startDate()
                                            ),
                                            "type": [
                                                "__typename":
                                                    "CommercePaymentMethodType",
                                                "description": "信用卡担保",
                                            ],
                                            "typeCode": "5.PMT",
                                            "typeEnum": "CREDIT_CARD_TYPE",
                                        ]
                                    ],
                                ]
                            ],
                            "status": nil,
                        ],
                    ],
                ]
            ]
        ]
    }
}
