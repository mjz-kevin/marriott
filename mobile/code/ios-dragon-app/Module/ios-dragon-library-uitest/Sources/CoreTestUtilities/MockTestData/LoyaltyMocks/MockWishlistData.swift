//
//  MockWishlistData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 7/8/25.
//

import Foundation

public struct MockWishlistData {
    
    public static func emptyWishlist() -> [String: Any] {
        return [
            "data": [
                "customerWishlist": [
                    "__typename": "WishlistResponse",
                    "lastModifiedDate": "2028-07-08T18:24:05.861Z",
                    "wishlists": []
                ]
            ]
        ]
    }
    
    public static func wishlistMutation() -> [String: Any] {
        return [
            "data": [
                "createCustomerWishlist": [
                    "__typename": "CreateCustomerWishlistResponse",
                    "status": [
                        [
                            "__typename": "ResponseSuccess",
                            "code": "SUCCESS",
                            "httpStatus": 200,
                            "messages": [],
                            "errors": nil,
                            "warnings": nil
                        ]
                    ]
                ]
            ]
        ]
        
    }
    
    public static func newWishlist() -> [String: Any] {
        return [
            "data": [
                "customerWishlist": [
                    "__typename": "WishlistResponse",
                    "lastModifiedDate": "2028-07-08T22:04:51.794Z",
                    "wishlists": [
                        [
                            "__typename": "CustomerWishlist",
                            "name": "Wishlist1",
                            "id": "A3D89334-DD8F-4ABD-9A05-FE19B587D01B",
                            "startDate": "2025-07-08T22:04:51.146Z",
                            "endDate": "2028-07-08T22:04:51.146Z",
                            "numberOfRooms": 1,
                            "numberOfGuests": 1,
                            "properties": []
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func renameWishlist() -> [String: Any] {
        return [
            "data": [
                "customerWishlist": [
                    "__typename": "WishlistResponse",
                    "lastModifiedDate": "2028-07-08T22:04:51.794Z",
                    "wishlists": [
                        [
                            "__typename": "CustomerWishlist",
                            "name": "RenamedWishlist",
                            "id": "A3D89334-DD8F-4ABD-9A05-FE19B587D01B",
                            "startDate": "2025-07-08T22:04:51.146Z",
                            "endDate": "2028-07-08T22:04:51.146Z",
                            "numberOfRooms": 1,
                            "numberOfGuests": 1,
                            "properties": []
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func populatedWishlist() -> [String: Any] {
        return [
            "data": [
              "customerWishlist": [
                "__typename": "WishlistResponse",
                "lastModifiedDate": "2028-07-10T00:01:26.782Z",
                "wishlists": [
                  [
                    "__typename": "CustomerWishlist",
                    "name": "Wishlist1",
                    "id": "0FF6B669-3A3B-4CAC-B2D7-C45A4B2802D7",
                    "startDate": "2025-07-10T00:00:42.481+0000",
                    "endDate": "2028-07-10T00:00:42.481+0000",
                    "numberOfRooms": 1,
                    "numberOfGuests": 1,
                    "properties": [
                      [
                        "__typename": "Hotel",
                        "id": "NYCMQ",
                        "basicInformation": [
                          "__typename": "HotelBasicInformation",
                          "name": "New York Marriott Marquis",
                          "brand": [
                            "__typename": "Brand",
                            "id": "MC",
                            "code": nil
                          ],
                          "hasSpa": false,
                          "hasGolf": true,
                          "hasFitness": true,
                          "hasUniquePropertyLogo": false,
                          "newProperty": false,
                          "resort": false,
                          "latitude": 40.758855,
                          "longitude": -73.985869
                        ],
                        "reviews": [
                          "__typename": "Reviews",
                          "numberOfReviews": [
                            "__typename": "ReviewContent",
                            "count": 11669,
                            "description": "Based on 11669 guest reviews"
                          ],
                          "stars": [
                            "__typename": "starsContent",
                            "count": 4.2,
                            "description": "4.2 out of 5.0"
                          ]
                        ],
                        "media": [
                          "__typename": "HotelMediaContent",
                          "primaryImage": [
                            "__typename": "ProductImageConnection",
                            "edges": [
                              [
                                "__typename": "ProductImageConnectionEdge",
                                "node": [
                                  "__typename": "ProductImage",
                                  "imageUrls": [
                                    "__typename": "ImageRendition",
                                    "classicHorizontal": "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Hor"
                                  ],
                                  "imageSrc": "/content/dam/marriott-digital/mc/us-canada/hws/n/nycmq/en_us/photo/unlimited/assets/nycmq-exterior-0166.jpg",
                                  "title": "nycmq-exterior-0166",
                                  "caption": "Main Exterior",
                                  "isPrimary": true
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

