//
//  MockDragonHotelData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 10/13/25.
//

import Foundation

public struct MockDragonHotelData {
    public static func seGrowth() -> [String: Any] {
        return [
            "data": [
              "property": [
                "__typename": "Hotel",
                "id": "AQASE",
                "basicInformation": [
                  "__typename": "HotelBasicInformation",
                  "name": "SE Growth Test Hotel",
                  "propertyBrandCode": nil,
                  "brand": [
                    "__typename": "Brand",
                    "id": "SE",
                    "code": nil,
                    "name": "Series by Marriott",
                    "description": nil
                  ],
                  "hasFitness": true,
                  "hasGolf": false,
                  "hasSpa": false,
                  "offsetFromET": nil,
                  "gmtOffset": "-06:00",
                  "timeZone": nil,
                  "currency": "INR",
                  "displayName": nil
                ],
                "contactInformation": [
                  "__typename": "PropertyContactInformation",
                  "address": [
                    "__typename": "PropertyAddress",
                    "line1": "456 Resville Road",
                    "line2": nil,
                    "line3": nil,
                    "city": "Ross Island",
                    "stateProvince": nil,
                    "country": [
                      "__typename": "Lookup",
                      "code": "AQ",
                      "label": nil,
                      "description": "南极洲",
                      "enumCode": nil
                    ],
                    "postalCode": "00000",
                    "county": nil
                  ],
                  "contactNumbers": [
                    [
                      "__typename": "ContactNumber",
                      "type": [
                        "__typename": "Lookup",
                        "code": "phone",
                        "label": nil,
                        "description": "电话",
                        "enumCode": nil
                      ],
                      "phoneNumber": [
                        "__typename": "PhoneNumber",
                        "original": "+12345671234"
                      ]
                    ]
                  ]
                ],
                "otherPropertyInformation": [
                  "__typename": "PropertyOtherInformation",
                  "isDtt": false,
                  "hasMobileChat": nil
                ],
                "messages": [
                  "__typename": "PropertyMessageConnection",
                  "total": 2,
                  "edges": [
                    [
                      "__typename": "PropertyMessageEdge",
                      "node": [
                        "__typename": "PropertyMessage",
                        "text": "Testing Reno description",
                        "image": nil,
                        "expirationDate": nil,
                        "effectiveDate": "2025-06-10",
                        "categoryTypes": [
                          [
                            "__typename": "Lookup",
                            "code": "alerts",
                            "label": nil,
                            "description": "酒店提醒",
                            "enumCode": nil
                          ]
                        ],
                        "title": nil,
                        "url": nil,
                        "urlTitle": nil,
                        "suggestedSortOrder": nil
                      ]
                    ],
                    [
                      "__typename": "PropertyMessageEdge",
                      "node": [
                        "__typename": "PropertyMessage",
                        "text": "Pool closed for renovations",
                        "image": nil,
                        "expirationDate": nil,
                        "effectiveDate": "2025-03-21",
                        "categoryTypes": [
                          [
                            "__typename": "Lookup",
                            "code": "alerts",
                            "label": nil,
                            "description": "酒店提醒",
                            "enumCode": nil
                          ]
                        ],
                        "title": nil,
                        "url": nil,
                        "urlTitle": nil,
                        "suggestedSortOrder": nil
                      ]
                    ]
                  ]
                ],
                "media": [
                  "__typename": "HotelMediaContent",
                  "id": "AQASE",
                  "primaryImage": [
                    "__typename": "ProductImageConnection",
                    "edges": [
                      [
                        "__typename": "ProductImageConnectionEdge",
                        "node": [
                          "__typename": "ProductImage",
                          "id": nil,
                          "isPrimary": true,
                          "imageSrc": "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502.jpg",
                          "imageUrls": [
                            "__typename": "ImageRendition",
                            "panoramicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-pano-hor.jpg",
                            "panoramicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-pano-ver.jpg",
                            "wideHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-wide-hor.jpg",
                            "wideVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-wide-ver.jpg",
                            "featureHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-feature-hor.jpg",
                            "featureVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-feature-ver.jpg",
                            "classicHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-classic-hor.jpg",
                            "classicVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-classic-ver.jpg",
                            "standardHorizontal": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-standard-hor.jpg",
                            "standardVertical": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-standard-ver.jpg",
                            "square": "/content/dam/marriott-renditions/dm-static-renditions/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502-square.jpg",
                            "deviceSmall": nil,
                            "flex": nil
                          ],
                          "sortOrder": 1
                        ]
                      ]
                    ]
                  ]
                ],
                "restaurants": [
                  "__typename": "RestaurantConnection",
                  "edges": [
                    [
                      "__typename": "RestaurantEdge",
                      "node": [
                        "__typename": "Restaurant",
                        "id": "aqase.7172894",
                        "media": [
                          "__typename": "ProductMedia",
                          "imageConnection": nil
                        ],
                        "basicInformation": nil,
                        "imageUrl": nil,
                        "content": nil,
                        "productId": "7172894",
                        "suggestedSortOrder": nil
                      ]
                    ]
                  ]
                ],
                "spa": [
                  "__typename": "PropertySpaConnection",
                  "edges": []
                ],
                "golf": [
                  "__typename": "PropertyGolfConnection",
                  "edges": []
                ],
                "fitness": [
                  "__typename": "PropertyFitnessConnection",
                  "edges": [
                    [
                      "__typename": "PropertyFitnessEdge",
                      "node": [
                        "__typename": "PropertyFitness",
                        "id": "aqase.7172886",
                        "name": "Fitness Center",
                        "description": "Free weights,Cardiovascular Equipment",
                        "url": nil
                      ]
                    ],
                    [
                      "__typename": "PropertyFitnessEdge",
                      "node": [
                        "__typename": "PropertyFitness",
                        "id": "aqase.7172890",
                        "name": "Fitness Center",
                        "description": "Free weights,Cardiovascular Equipment",
                        "url": nil
                      ]
                    ]
                  ]
                ],
                "attractions": [
                  "__typename": "AttractionConnection",
                  "total": 3
                ],
                "transportation": [
                  [
                    "__typename": "PropertyTransportation",
                    "id": "TNM",
                    "attribute": nil,
                    "name": "Teniente R. Marsh Airport (TNM)",
                    "description": "Head east. Keep left at the fork, follow signs for Century Blvd and merge onto W Century Blvd. Travel 0.6 miles. Use the left 2 lanes to turn left onto Airport Blvd. Travel 0.2 miles to the hotel which will be on the right.",
                    "fees": [],
                    "type": [
                      "__typename": "Lookup",
                      "code": "Airport",
                      "label": nil,
                      "description": "机场",
                      "enumCode": nil
                    ]
                  ]
                ],
                "policies": [
                  "__typename": "PropertyPolicies",
                  "checkInTime": "15:00",
                  "checkOutTime": "11:00",
                  "smokefree": true,
                  "petPolicy": nil,
                  "petsAllowed": true,
                  "petsPolicyDescription": "100 USD Per Night",
                  "petsPolicyDetails": [
                    [
                      "__typename": "PropertyPetsPolicyDetails",
                      "refundableFee": nil,
                      "refundableFeeType": nil,
                      "nonRefundableFee": 50,
                      "nonRefundableFeeType": "Per Stay",
                      "numberAllowed": 3,
                      "additionalPetFee": nil,
                      "additionalPetFeeType": nil,
                      "weightRestricted": nil,
                      "maxWeight": nil
                    ]
                  ]
                ]
              ]
            ]            
          ]
    }
}

