//
//  MockDragonRoomData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/20/25.
//

import Foundation

public struct MockDragonRoomData {
    
    public static func inStay() -> [String: Any] {
        return [
            "data": [
              "commerce": [
                "__typename": "CommerceQuery",
                "product": [
                  "__typename": "CommerceProductQuery",
                  "room": [
                    "__typename": "HotelRoom",
                    "id": "QVFBU0V8TVJZQ3xRTlFOfDIwMjUtMTAtMTR8MjAyNS0xMC0yM3wzZmE0N2I4MS1hYTg0LTRhZWYtYTNlZC02M2I0YjQ0OTU4ZjU",
                    "rates": [
                      "__typename": "HotelRoomRate",
                      "name": "兑换",
                      "description": nil,
                      "isGuestViewable": false,
                      "rateModes": [
                        "__typename": "HotelRoomRateModesPoints",
                        "pointsPerUnit": [
                          "__typename": "RateAmountPoints",
                          "freeNights": 1,
                          "freeNightsPoints": nil,
                          "isSeasonalRedemption": false,
                          "points": 87000,
                          "pointsSaved": nil
                        ],
                        "totalGuestNonViewableRatePerUnit": nil
                      ]
                    ],
                    "rateDetails": [
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": true,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-14",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 1,
                            "freeNightsPoints": 14000,
                            "isSeasonalRedemption": false,
                            "points": nil,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-15",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 14000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-16",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 14000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-17",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 15000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-18",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 16000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-19",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 14000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": true,
                        "startDate": "2025-10-20",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": 14000,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": false,
                        "startDate": "2025-10-21",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": nil,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ],
                      [
                        "__typename": "HotelRoomRateDetails",
                        "id": "MRYC",
                        "name": "兑换",
                        "description": nil,
                        "isFreeNight": false,
                        "isGuestViewable": false,
                        "awardQuantity": 0,
                        "awardPointTotal": 0,
                        "certificateNumber": nil,
                        "fnaTopOffPoints": 0,
                        "isMembersOnly": false,
                        "isRedemption": false,
                        "startDate": "2025-10-22",
                        "lengthOfStay": 1,
                        "rateModes": [
                          "__typename": "HotelRoomRateDetailsRateModesPoints",
                          "pointsPerUnit": [
                            "__typename": "RateAmountPoints",
                            "freeNights": 0,
                            "freeNightsPoints": 0,
                            "isSeasonalRedemption": false,
                            "points": nil,
                            "pointsSaved": nil
                          ]
                        ],
                        "ratePlanType": [
                          "__typename": "Lookup",
                          "code": "29.RPT",
                          "label": nil,
                          "description": "标准兑换房价",
                          "enumCode": "STANDARD_REDEMPTION_RATE"
                        ],
                        "segment": 1,
                        "rateAmountsByMode": [
                          "__typename": "HotelRoomDetailedRateAmountsByMode",
                          "roomRate": nil
                        ]
                      ]
                    ],
                    "nightlyProducts": [],
                    "media": [
                      "__typename": "HotelRoomMediaContent",
                      "primaryImage": nil,
                      "photoGallery": [
                        "__typename": "HotelRoomProductImageConnection",
                        "edges": [
                          [
                            "__typename": "ProductImageConnectionEdge",
                            "node": [
                              "__typename": "ProductImage",
                              "id": nil,
                              "isPrimary": false,
                              "imageSrc": "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347.jpg",
                              "imageUrls": [
                                "__typename": "ImageRendition",
                                "panoramicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-pano-hor.jpg",
                                "panoramicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-pano-ver.jpg",
                                "wideHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-wide-hor.jpg",
                                "wideVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-wide-ver.jpg",
                                "featureHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-feature-hor.jpg",
                                "featureVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-feature-ver.jpg",
                                "classicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-classic-hor.jpg",
                                "classicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-classic-ver.jpg",
                                "standardHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-standard-hor.jpg",
                                "standardVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-standard-ver.jpg",
                                "square": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-square.jpg",
                                "deviceSmall": nil,
                                "flex": nil
                              ],
                              "sortOrder": 1
                            ]
                          ],
                          [
                            "__typename": "ProductImageConnectionEdge",
                            "node": [
                              "__typename": "ProductImage",
                              "id": nil,
                              "isPrimary": false,
                              "imageSrc": "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067.jpg",
                              "imageUrls": [
                                "__typename": "ImageRendition",
                                "panoramicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-pano-hor.jpg",
                                "panoramicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-pano-ver.jpg",
                                "wideHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-wide-hor.jpg",
                                "wideVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-wide-ver.jpg",
                                "featureHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-feature-hor.jpg",
                                "featureVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-feature-ver.jpg",
                                "classicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-classic-hor.jpg",
                                "classicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-classic-ver.jpg",
                                "standardHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-standard-hor.jpg",
                                "standardVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-standard-ver.jpg",
                                "square": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-square.jpg",
                                "deviceSmall": nil,
                                "flex": nil
                              ],
                              "sortOrder": 2
                            ]
                          ]
                        ]
                      ]
                    ],
                    "totalPricing": [
                      "__typename": "HotelRoomTotalPricing",
                      "quantity": 1,
                      "childAges": [],
                      "numberInParty": 1,
                      "isGuestViewable": false,
                      "additionalContent": [
                        "如欲了解相应税项、费用和住宿总价，请联系酒店。"
                      ],
                      "rateAmountsByMode": [
                        "__typename": "HotelRoomTotalPricingRateAmountsByMode",
                        "advancePurchaseAmount": nil,
                        "grandTotal": nil,
                        "subtotalPerQuantity": nil,
                        "subtotalPlusFeesPerQuantity": nil,
                        "subtotalPlusMandatoryFeesPerQuantity": nil,
                        "totalMandatoryFeesPerQuantity": nil,
                        "totalTaxesPerQuantity": nil,
                        "cancelFee": nil,
                        "pointsPerQuantity": [
                          "__typename": "RateAmount",
                          "rateMode": [
                            "__typename": "Lookup",
                            "code": "points-per-quantity",
                            "label": nil,
                            "description": "每数量的兑换房价",
                            "enumCode": nil
                          ],
                          "rateUnit": [
                            "__typename": "Lookup",
                            "code": "per-stay",
                            "label": nil,
                            "description": "全部房费按套餐价格收取",
                            "enumCode": nil
                          ],
                          "amount": nil,
                          "fees": nil,
                          "taxes": nil,
                          "totalAmount": nil,
                          "points": 87000,
                          "pointsSaved": 0,
                          "freeNights": 1,
                          "freeNightsPoints": nil,
                          "isSeasonalRedemption": false,
                          "pointsToPurchase": nil,
                          "amountPlusMandatoryFees": nil,
                          "mandatoryFees": nil,
                          "nonFreeNightPoints": nil
                        ]
                      ],
                      "rateModes": [
                        "__typename": "HotelRoomTotalPricingRateModes",
                        "grandTotal": nil,
                        "subtotalPerQuantity": nil,
                        "subtotalPlusFeesPerQuantity": nil,
                        "subtotalPlusMandatoryFeesPerQuantity": nil,
                        "subtotalPlusMandatoryFees": nil,
                        "totalMandatoryFeesPerQuantity": nil,
                        "totalTaxesPerQuantity": nil,
                        "pointsPerQuantity": [
                          "__typename": "RateAmountPoints",
                          "freeNights": 1,
                          "freeNightsPoints": nil,
                          "isSeasonalRedemption": false,
                          "points": 87000,
                          "pointsSaved": nil
                        ],
                        "totalPoints": [
                          "__typename": "RateAmountPoints",
                          "freeNights": 1,
                          "freeNightsPoints": nil,
                          "isSeasonalRedemption": false,
                          "points": 87000,
                          "pointsSaved": nil
                        ],
                        "cancelFee": nil
                      ]
                    ],
                    "alerts": [],
                    "termsAndConditions": [
                      "__typename": "HotelRoomTermsAndConditions",
                      "cancelFee": nil,
                      "cancellationPolicy": nil,
                      "certificationRequired": false,
                      "depositPolicy": nil,
                      "freeCancellationUntil": nil,
                      "guaranteePolicy": nil,
                      "maximumOccupancy": 4,
                      "mustAcceptTermsAndConditions": false,
                      "rewardBenefit": [
                        "__typename": "HotelRoomTermsAndConditionsRewardBenefit",
                        "descriptions": nil,
                        "invoked": nil
                      ],
                      "rules": [
                        [
                          "__typename": "HotelRoomRule",
                          "dateTime": nil,
                          "descriptions": [
                            "请注意，如坚持在该截止期限后取消预订，则需要缴付一定费用。如果您已经支付预付款，我们将扣留全部或部分预付款。如果您尚未支付预付款，我们将从您的信用卡中扣除。"
                          ],
                          "isModifiable": nil,
                          "nonRefundable": false,
                          "ordinal": nil,
                          "type": [
                            "__typename": "Lookup",
                            "code": "CF",
                            "label": nil,
                            "description": "取消费用",
                            "enumCode": nil
                          ],
                          "feeBasis": [
                            "__typename": "HotelRoomFeeBasis",
                            "type": [
                              "__typename": "Lookup",
                              "code": "by-night",
                              "label": nil,
                              "description": "按住宿晚数计费",
                              "enumCode": nil
                            ],
                            "value": "1"
                          ],
                          "includesTax": true,
                          "depositMethod": nil,
                          "mailPaymentTo": nil,
                          "stayPortion": [
                            "__typename": "Lookup",
                            "code": "first-night",
                            "label": nil,
                            "description": "首晚",
                            "enumCode": nil
                          ],
                          "mustStay": [
                            "__typename": "HotelRoomMustStay",
                            "type": nil,
                            "value": nil
                          ],
                          "mustArriveOnDaysOfWeek": nil,
                          "mustStayOverDaysOfWeek": nil,
                          "timeOffset": [
                            "__typename": "HotelRoomTimeOffset",
                            "offset": nil,
                            "time": nil,
                            "days": nil
                          ],
                          "autocancel": nil
                        ],
                        [
                          "__typename": "HotelRoomRule",
                          "dateTime": "2025-10-14T18:00:00Z",
                          "descriptions": [
                            "我们需要您提供信用卡号码来预订客房。"
                          ],
                          "isModifiable": nil,
                          "nonRefundable": nil,
                          "ordinal": nil,
                          "type": [
                            "__typename": "Lookup",
                            "code": "GP",
                            "label": nil,
                            "description": "担保政策",
                            "enumCode": nil
                          ],
                          "feeBasis": [
                            "__typename": "HotelRoomFeeBasis",
                            "type": nil,
                            "value": nil
                          ],
                          "includesTax": nil,
                          "depositMethod": nil,
                          "mailPaymentTo": nil,
                          "stayPortion": nil,
                          "mustStay": [
                            "__typename": "HotelRoomMustStay",
                            "type": nil,
                            "value": nil
                          ],
                          "mustArriveOnDaysOfWeek": nil,
                          "mustStayOverDaysOfWeek": nil,
                          "timeOffset": [
                            "__typename": "HotelRoomTimeOffset",
                            "offset": [
                              "__typename": "Lookup",
                              "code": "at-time-of-booking",
                              "label": nil,
                              "description": "预订时",
                              "enumCode": nil
                            ],
                            "time": nil,
                            "days": 0
                          ],
                          "autocancel": false
                        ],
                        [
                          "__typename": "HotelRoomRule",
                          "dateTime": "2025-10-12T23:59:00Z",
                          "descriptions": [
                            "您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 2025-10-12。"
                          ],
                          "isModifiable": true,
                          "nonRefundable": nil,
                          "ordinal": nil,
                          "type": [
                            "__typename": "Lookup",
                            "code": "CP",
                            "label": nil,
                            "description": "取消政策",
                            "enumCode": nil
                          ],
                          "feeBasis": [
                            "__typename": "HotelRoomFeeBasis",
                            "type": nil,
                            "value": nil
                          ],
                          "includesTax": nil,
                          "depositMethod": nil,
                          "mailPaymentTo": nil,
                          "stayPortion": nil,
                          "mustStay": [
                            "__typename": "HotelRoomMustStay",
                            "type": nil,
                            "value": nil
                          ],
                          "mustArriveOnDaysOfWeek": nil,
                          "mustStayOverDaysOfWeek": nil,
                          "timeOffset": [
                            "__typename": "HotelRoomTimeOffset",
                            "offset": [
                              "__typename": "Lookup",
                              "code": "days-before-arrival",
                              "label": nil,
                              "description": "抵达前   天",
                              "enumCode": nil
                            ],
                            "time": nil,
                            "days": 2
                          ],
                          "autocancel": nil
                        ],
                        [
                          "__typename": "HotelRoomRule",
                          "dateTime": nil,
                          "descriptions": [
                            "您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 2025-10-12。",
                            "请注意，如坚持在该截止期限后取消预订，则需要缴付一定费用。如果您已经支付预付款，我们将扣留全部或部分预付款。如果您尚未支付预付款，我们将从您的信用卡中扣除。"
                          ],
                          "isModifiable": nil,
                          "nonRefundable": false,
                          "ordinal": nil,
                          "type": [
                            "__typename": "Lookup",
                            "code": "CPC",
                            "label": nil,
                            "description": "Cancellation Penalty and Cancellation Fee",
                            "enumCode": nil
                          ],
                          "feeBasis": [
                            "__typename": "HotelRoomFeeBasis",
                            "type": [
                              "__typename": "Lookup",
                              "code": "by-night",
                              "label": nil,
                              "description": "按住宿晚数计费",
                              "enumCode": nil
                            ],
                            "value": "1"
                          ],
                          "includesTax": true,
                          "depositMethod": nil,
                          "mailPaymentTo": nil,
                          "stayPortion": [
                            "__typename": "Lookup",
                            "code": "first-night",
                            "label": nil,
                            "description": "首晚",
                            "enumCode": nil
                          ],
                          "mustStay": [
                            "__typename": "HotelRoomMustStay",
                            "type": nil,
                            "value": nil
                          ],
                          "mustArriveOnDaysOfWeek": nil,
                          "mustStayOverDaysOfWeek": nil,
                          "timeOffset": [
                            "__typename": "HotelRoomTimeOffset",
                            "offset": nil,
                            "time": nil,
                            "days": nil
                          ],
                          "autocancel": nil
                        ]
                      ],
                      "verificationRequired": false
                    ],
                    "descriptions": [
                      "__typename": "HotelRoomDescriptions",
                      "name": "标准客房",
                      "description": "客房, 2 张大床 (高低床)",
                      "details": [
                        [
                          "__typename": "HotelRoomDescriptionDetails",
                          "type": [
                            "__typename": "Lookup",
                            "code": "3",
                            "label": nil,
                            "description": "床和床上用品",
                            "enumCode": nil
                          ],
                          "descriptions": [
                            "至多容纳人数: 4",
                            "2 张大床 (高低床)",
                            "不允许加床",
                            "不允许婴儿床"
                          ]
                        ],
                        [
                          "__typename": "HotelRoomDescriptionDetails",
                          "type": [
                            "__typename": "Lookup",
                            "code": "8",
                            "label": nil,
                            "description": "客房特色",
                            "enumCode": nil
                          ],
                          "descriptions": [
                            "1250平方英尺/113平方米",
                            "此客房为无烟房"
                          ]
                        ],
                        [
                          "__typename": "HotelRoomDescriptionDetails",
                          "type": [
                            "__typename": "Lookup",
                            "code": "9",
                            "label": nil,
                            "description": "网络及电话",
                            "enumCode": nil
                          ],
                          "descriptions": [
                            "电话: 1",
                            "无线上网（免费）"
                          ]
                        ],
                        [
                          "__typename": "HotelRoomDescriptionDetails",
                          "type": [
                            "__typename": "Lookup",
                            "code": "12",
                            "label": nil,
                            "description": "无障碍式客房特色",
                            "enumCode": nil
                          ],
                          "descriptions": [
                            "此房型不提供无障碍客房",
                            "此房型不提供带无障碍淋浴间的无障碍客房",
                            "此房型不提供听力无障碍客房"
                          ]
                        ]
                      ]
                    ],
                    "basicInformation": [
                      "__typename": "HotelRoomBasicInformation",
                      "category": [
                        "__typename": "Lookup",
                        "code": "sleeping-rooms",
                        "label": nil,
                        "description": "卧室",
                        "enumCode": nil
                      ],
                      "description": "客房, 2 张大床 (高低床)",
                      "name": "标准客房",
                      "startDate": "2025-10-14",
                      "endDate": "2025-10-23",
                      "lengthOfStay": 9,
                      "ratePlan": [
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-14",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": true,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-15",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-16",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-17",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-18",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-19",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-20",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": true,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-21",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": false,
                          "miniHotelCode": nil
                        ],
                        [
                          "__typename": "HotelRoomBasicInfoRatePlan",
                          "date": "2025-10-22",
                          "ratePlanType": "29.RPT",
                          "ratePlanCode": "MRYC",
                          "isGuestViewable": false,
                          "marketCode": "25MRYC",
                          "isFreeNight": false,
                          "segment": 1,
                          "isRedemption": false,
                          "miniHotelCode": nil
                        ]
                      ],
                      "isRedemption": true,
                      "freeCancellationUntil": "2025-10-12T00:00:00Z",
                      "productType": nil,
                      "type": "qnqn",
                      "longDescription": "标准客房, 客房, 2 张大床 (高低床)"
                    ]
                  ]
                ]
              ],
              "product": [
                "__typename": "HotelRoom",
                "id": "QVFBU0V8TVJZQ3xRTlFOfDIwMjUtMTAtMTR8MjAyNS0xMC0yM3wzZmE0N2I4MS1hYTg0LTRhZWYtYTNlZC02M2I0YjQ0OTU4ZjU",
                "rates": [
                  "__typename": "HotelRoomRate",
                  "name": "兑换",
                  "description": nil,
                  "isGuestViewable": false,
                  "rateModes": [
                    "__typename": "HotelRoomRateModesPoints",
                    "pointsPerUnit": [
                      "__typename": "RateAmountPoints",
                      "freeNights": 1,
                      "freeNightsPoints": nil,
                      "isSeasonalRedemption": false,
                      "points": 87000,
                      "pointsSaved": nil
                    ],
                    "totalGuestNonViewableRatePerUnit": nil
                  ]
                ],
                "rateDetails": [
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": true,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-14",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 1,
                        "freeNightsPoints": 14000,
                        "isSeasonalRedemption": false,
                        "points": nil,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-15",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 14000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-16",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 14000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-17",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 15000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-18",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 16000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-19",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 14000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": true,
                    "startDate": "2025-10-20",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": 14000,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": false,
                    "startDate": "2025-10-21",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": nil,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ],
                  [
                    "__typename": "HotelRoomRateDetails",
                    "id": "MRYC",
                    "name": "兑换",
                    "description": nil,
                    "isFreeNight": false,
                    "isGuestViewable": false,
                    "awardQuantity": 0,
                    "awardPointTotal": 0,
                    "certificateNumber": nil,
                    "fnaTopOffPoints": 0,
                    "isMembersOnly": false,
                    "isRedemption": false,
                    "startDate": "2025-10-22",
                    "lengthOfStay": 1,
                    "rateModes": [
                      "__typename": "HotelRoomRateDetailsRateModesPoints",
                      "pointsPerUnit": [
                        "__typename": "RateAmountPoints",
                        "freeNights": 0,
                        "freeNightsPoints": 0,
                        "isSeasonalRedemption": false,
                        "points": nil,
                        "pointsSaved": nil
                      ]
                    ],
                    "ratePlanType": [
                      "__typename": "Lookup",
                      "code": "29.RPT",
                      "label": nil,
                      "description": "标准兑换房价",
                      "enumCode": "STANDARD_REDEMPTION_RATE"
                    ],
                    "segment": 1,
                    "rateAmountsByMode": [
                      "__typename": "HotelRoomDetailedRateAmountsByMode",
                      "roomRate": nil
                    ]
                  ]
                ],
                "nightlyProducts": [],
                "media": [
                  "__typename": "HotelRoomMediaContent",
                  "primaryImage": nil,
                  "photoGallery": [
                    "__typename": "HotelRoomProductImageConnection",
                    "edges": [
                      [
                        "__typename": "ProductImageConnectionEdge",
                        "node": [
                          "__typename": "ProductImage",
                          "id": nil,
                          "isPrimary": false,
                          "imageSrc": "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347.jpg",
                          "imageUrls": [
                            "__typename": "ImageRendition",
                            "panoramicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-pano-hor.jpg",
                            "panoramicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-pano-ver.jpg",
                            "wideHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-wide-hor.jpg",
                            "wideVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-wide-ver.jpg",
                            "featureHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-feature-hor.jpg",
                            "featureVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-feature-ver.jpg",
                            "classicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-classic-hor.jpg",
                            "classicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-classic-ver.jpg",
                            "standardHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-standard-hor.jpg",
                            "standardVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-standard-ver.jpg",
                            "square": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1761592239-edit-10347-square.jpg",
                            "deviceSmall": nil,
                            "flex": nil
                          ],
                          "sortOrder": 1
                        ]
                      ],
                      [
                        "__typename": "ProductImageConnectionEdge",
                        "node": [
                          "__typename": "ProductImage",
                          "id": nil,
                          "isPrimary": false,
                          "imageSrc": "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067.jpg",
                          "imageUrls": [
                            "__typename": "ImageRendition",
                            "panoramicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-pano-hor.jpg",
                            "panoramicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-pano-ver.jpg",
                            "wideHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-wide-hor.jpg",
                            "wideVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-wide-ver.jpg",
                            "featureHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-feature-hor.jpg",
                            "featureVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-feature-ver.jpg",
                            "classicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-classic-hor.jpg",
                            "classicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-classic-ver.jpg",
                            "standardHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-standard-hor.jpg",
                            "standardVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-standard-ver.jpg",
                            "square": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty1414796349-edit-34067-square.jpg",
                            "deviceSmall": nil,
                            "flex": nil
                          ],
                          "sortOrder": 2
                        ]
                      ]
                    ]
                  ]
                ],
                "totalPricing": [
                  "__typename": "HotelRoomTotalPricing",
                  "quantity": 1,
                  "childAges": [],
                  "numberInParty": 1,
                  "isGuestViewable": false,
                  "additionalContent": [
                    "如欲了解相应税项、费用和住宿总价，请联系酒店。"
                  ],
                  "rateAmountsByMode": [
                    "__typename": "HotelRoomTotalPricingRateAmountsByMode",
                    "advancePurchaseAmount": nil,
                    "grandTotal": nil,
                    "subtotalPerQuantity": nil,
                    "subtotalPlusFeesPerQuantity": nil,
                    "subtotalPlusMandatoryFeesPerQuantity": nil,
                    "totalMandatoryFeesPerQuantity": nil,
                    "totalTaxesPerQuantity": nil,
                    "cancelFee": nil,
                    "pointsPerQuantity": [
                      "__typename": "RateAmount",
                      "rateMode": [
                        "__typename": "Lookup",
                        "code": "points-per-quantity",
                        "label": nil,
                        "description": "每数量的兑换房价",
                        "enumCode": nil
                      ],
                      "rateUnit": [
                        "__typename": "Lookup",
                        "code": "per-stay",
                        "label": nil,
                        "description": "全部房费按套餐价格收取",
                        "enumCode": nil
                      ],
                      "amount": nil,
                      "fees": nil,
                      "taxes": nil,
                      "totalAmount": nil,
                      "points": 87000,
                      "pointsSaved": 0,
                      "freeNights": 1,
                      "freeNightsPoints": nil,
                      "isSeasonalRedemption": false,
                      "pointsToPurchase": nil,
                      "amountPlusMandatoryFees": nil,
                      "mandatoryFees": nil,
                      "nonFreeNightPoints": nil
                    ]
                  ],
                  "rateModes": [
                    "__typename": "HotelRoomTotalPricingRateModes",
                    "grandTotal": nil,
                    "subtotalPerQuantity": nil,
                    "subtotalPlusFeesPerQuantity": nil,
                    "subtotalPlusMandatoryFeesPerQuantity": nil,
                    "subtotalPlusMandatoryFees": nil,
                    "totalMandatoryFeesPerQuantity": nil,
                    "totalTaxesPerQuantity": nil,
                    "pointsPerQuantity": [
                      "__typename": "RateAmountPoints",
                      "freeNights": 1,
                      "freeNightsPoints": nil,
                      "isSeasonalRedemption": false,
                      "points": 87000,
                      "pointsSaved": nil
                    ],
                    "totalPoints": [
                      "__typename": "RateAmountPoints",
                      "freeNights": 1,
                      "freeNightsPoints": nil,
                      "isSeasonalRedemption": false,
                      "points": 87000,
                      "pointsSaved": nil
                    ],
                    "cancelFee": nil
                  ]
                ],
                "alerts": [],
                "termsAndConditions": [
                  "__typename": "HotelRoomTermsAndConditions",
                  "cancelFee": nil,
                  "cancellationPolicy": nil,
                  "certificationRequired": false,
                  "depositPolicy": nil,
                  "freeCancellationUntil": nil,
                  "guaranteePolicy": nil,
                  "maximumOccupancy": 4,
                  "mustAcceptTermsAndConditions": false,
                  "rewardBenefit": [
                    "__typename": "HotelRoomTermsAndConditionsRewardBenefit",
                    "descriptions": nil,
                    "invoked": nil
                  ],
                  "rules": [
                    [
                      "__typename": "HotelRoomRule",
                      "dateTime": nil,
                      "descriptions": [
                        "请注意，如坚持在该截止期限后取消预订，则需要缴付一定费用。如果您已经支付预付款，我们将扣留全部或部分预付款。如果您尚未支付预付款，我们将从您的信用卡中扣除。"
                      ],
                      "isModifiable": nil,
                      "nonRefundable": false,
                      "ordinal": nil,
                      "type": [
                        "__typename": "Lookup",
                        "code": "CF",
                        "label": nil,
                        "description": "取消费用",
                        "enumCode": nil
                      ],
                      "feeBasis": [
                        "__typename": "HotelRoomFeeBasis",
                        "type": [
                          "__typename": "Lookup",
                          "code": "by-night",
                          "label": nil,
                          "description": "按住宿晚数计费",
                          "enumCode": nil
                        ],
                        "value": "1"
                      ],
                      "includesTax": true,
                      "depositMethod": nil,
                      "mailPaymentTo": nil,
                      "stayPortion": [
                        "__typename": "Lookup",
                        "code": "first-night",
                        "label": nil,
                        "description": "首晚",
                        "enumCode": nil
                      ],
                      "mustStay": [
                        "__typename": "HotelRoomMustStay",
                        "type": nil,
                        "value": nil
                      ],
                      "mustArriveOnDaysOfWeek": nil,
                      "mustStayOverDaysOfWeek": nil,
                      "timeOffset": [
                        "__typename": "HotelRoomTimeOffset",
                        "offset": nil,
                        "time": nil,
                        "days": nil
                      ],
                      "autocancel": nil
                    ],
                    [
                      "__typename": "HotelRoomRule",
                      "dateTime": "2025-10-14T18:00:00Z",
                      "descriptions": [
                        "我们需要您提供信用卡号码来预订客房。"
                      ],
                      "isModifiable": nil,
                      "nonRefundable": nil,
                      "ordinal": nil,
                      "type": [
                        "__typename": "Lookup",
                        "code": "GP",
                        "label": nil,
                        "description": "担保政策",
                        "enumCode": nil
                      ],
                      "feeBasis": [
                        "__typename": "HotelRoomFeeBasis",
                        "type": nil,
                        "value": nil
                      ],
                      "includesTax": nil,
                      "depositMethod": nil,
                      "mailPaymentTo": nil,
                      "stayPortion": nil,
                      "mustStay": [
                        "__typename": "HotelRoomMustStay",
                        "type": nil,
                        "value": nil
                      ],
                      "mustArriveOnDaysOfWeek": nil,
                      "mustStayOverDaysOfWeek": nil,
                      "timeOffset": [
                        "__typename": "HotelRoomTimeOffset",
                        "offset": [
                          "__typename": "Lookup",
                          "code": "at-time-of-booking",
                          "label": nil,
                          "description": "预订时",
                          "enumCode": nil
                        ],
                        "time": nil,
                        "days": 0
                      ],
                      "autocancel": false
                    ],
                    [
                      "__typename": "HotelRoomRule",
                      "dateTime": "2025-10-12T23:59:00Z",
                      "descriptions": [
                        "您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 2025-10-12。"
                      ],
                      "isModifiable": true,
                      "nonRefundable": nil,
                      "ordinal": nil,
                      "type": [
                        "__typename": "Lookup",
                        "code": "CP",
                        "label": nil,
                        "description": "取消政策",
                        "enumCode": nil
                      ],
                      "feeBasis": [
                        "__typename": "HotelRoomFeeBasis",
                        "type": nil,
                        "value": nil
                      ],
                      "includesTax": nil,
                      "depositMethod": nil,
                      "mailPaymentTo": nil,
                      "stayPortion": nil,
                      "mustStay": [
                        "__typename": "HotelRoomMustStay",
                        "type": nil,
                        "value": nil
                      ],
                      "mustArriveOnDaysOfWeek": nil,
                      "mustStayOverDaysOfWeek": nil,
                      "timeOffset": [
                        "__typename": "HotelRoomTimeOffset",
                        "offset": [
                          "__typename": "Lookup",
                          "code": "days-before-arrival",
                          "label": nil,
                          "description": "抵达前   天",
                          "enumCode": nil
                        ],
                        "time": nil,
                        "days": 2
                      ],
                      "autocancel": nil
                    ],
                    [
                      "__typename": "HotelRoomRule",
                      "dateTime": nil,
                      "descriptions": [
                        "您可于酒店当地时间夜间 11:59 之前免费取消您的预订，截止日期为 2025-10-12。",
                        "请注意，如坚持在该截止期限后取消预订，则需要缴付一定费用。如果您已经支付预付款，我们将扣留全部或部分预付款。如果您尚未支付预付款，我们将从您的信用卡中扣除。"
                      ],
                      "isModifiable": nil,
                      "nonRefundable": false,
                      "ordinal": nil,
                      "type": [
                        "__typename": "Lookup",
                        "code": "CPC",
                        "label": nil,
                        "description": "Cancellation Penalty and Cancellation Fee",
                        "enumCode": nil
                      ],
                      "feeBasis": [
                        "__typename": "HotelRoomFeeBasis",
                        "type": [
                          "__typename": "Lookup",
                          "code": "by-night",
                          "label": nil,
                          "description": "按住宿晚数计费",
                          "enumCode": nil
                        ],
                        "value": "1"
                      ],
                      "includesTax": true,
                      "depositMethod": nil,
                      "mailPaymentTo": nil,
                      "stayPortion": [
                        "__typename": "Lookup",
                        "code": "first-night",
                        "label": nil,
                        "description": "首晚",
                        "enumCode": nil
                      ],
                      "mustStay": [
                        "__typename": "HotelRoomMustStay",
                        "type": nil,
                        "value": nil
                      ],
                      "mustArriveOnDaysOfWeek": nil,
                      "mustStayOverDaysOfWeek": nil,
                      "timeOffset": [
                        "__typename": "HotelRoomTimeOffset",
                        "offset": nil,
                        "time": nil,
                        "days": nil
                      ],
                      "autocancel": nil
                    ]
                  ],
                  "verificationRequired": false
                ],
                "descriptions": [
                  "__typename": "HotelRoomDescriptions",
                  "name": "标准客房",
                  "description": "客房, 2 张大床 (高低床)",
                  "details": [
                    [
                      "__typename": "HotelRoomDescriptionDetails",
                      "type": [
                        "__typename": "Lookup",
                        "code": "3",
                        "label": nil,
                        "description": "床和床上用品",
                        "enumCode": nil
                      ],
                      "descriptions": [
                        "至多容纳人数: 4",
                        "2 张大床 (高低床)",
                        "不允许加床",
                        "不允许婴儿床"
                      ]
                    ],
                    [
                      "__typename": "HotelRoomDescriptionDetails",
                      "type": [
                        "__typename": "Lookup",
                        "code": "8",
                        "label": nil,
                        "description": "客房特色",
                        "enumCode": nil
                      ],
                      "descriptions": [
                        "1250平方英尺/113平方米",
                        "此客房为无烟房"
                      ]
                    ],
                    [
                      "__typename": "HotelRoomDescriptionDetails",
                      "type": [
                        "__typename": "Lookup",
                        "code": "9",
                        "label": nil,
                        "description": "网络及电话",
                        "enumCode": nil
                      ],
                      "descriptions": [
                        "电话: 1",
                        "无线上网（免费）"
                      ]
                    ],
                    [
                      "__typename": "HotelRoomDescriptionDetails",
                      "type": [
                        "__typename": "Lookup",
                        "code": "12",
                        "label": nil,
                        "description": "无障碍式客房特色",
                        "enumCode": nil
                      ],
                      "descriptions": [
                        "此房型不提供无障碍客房",
                        "此房型不提供带无障碍淋浴间的无障碍客房",
                        "此房型不提供听力无障碍客房"
                      ]
                    ]
                  ]
                ],
                "basicInformation": [
                  "__typename": "HotelRoomBasicInformation",
                  "category": [
                    "__typename": "Lookup",
                    "code": "sleeping-rooms",
                    "label": nil,
                    "description": "卧室",
                    "enumCode": nil
                  ],
                  "description": "客房, 2 张大床 (高低床)",
                  "name": "标准客房",
                  "startDate": "2025-10-14",
                  "endDate": "2025-10-23",
                  "lengthOfStay": 9,
                  "ratePlan": [
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-14",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": true,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-15",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-16",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-17",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-18",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-19",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-20",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": true,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-21",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": false,
                      "miniHotelCode": nil
                    ],
                    [
                      "__typename": "HotelRoomBasicInfoRatePlan",
                      "date": "2025-10-22",
                      "ratePlanType": "29.RPT",
                      "ratePlanCode": "MRYC",
                      "isGuestViewable": false,
                      "marketCode": "25MRYC",
                      "isFreeNight": false,
                      "segment": 1,
                      "isRedemption": false,
                      "miniHotelCode": nil
                    ]
                  ],
                  "isRedemption": true,
                  "freeCancellationUntil": "2025-10-12T00:00:00Z",
                  "productType": nil,
                  "type": "qnqn",
                  "longDescription": "标准客房, 客房, 2 张大床 (高低床)"
                ]
              ]
            ]
          ]
    }
}
