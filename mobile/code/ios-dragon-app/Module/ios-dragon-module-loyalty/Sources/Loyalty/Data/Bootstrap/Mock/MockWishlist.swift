//
//  MockWishlistEmpty.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/7/25.
//
import UXL

struct MockWishlist: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery
    
    static var mockResultString: String {
        """
        {
          "data": {
            "customerWishlist": {
              "__typename": "WishlistResponse",
              "lastModifiedDate": "2025-05-08T22:35:05.904Z",
              "wishlists": [
                {
                  "__typename": "CustomerWishlist",
                  "name": "New York, NY",
                  "id": "09A31A4B-E937-4F35-845B-FDF884A1F16D",
                  "startDate": "2025-05-08T22:31:36.647+0000",
                  "endDate": "2025-05-08T22:31:36.647+0000",
                  "numberOfRooms": 1,
                  "numberOfGuests": 1,
                  "properties": []
                },
                {
                  "__typename": "CustomerWishlist",
                  "name": "Sample Wishlist",
                  "id": "18B191DC-3399-485D-B8BB-A1C566412689",
                  "startDate": "2025-05-08T22:31:36.650+0000",
                  "endDate": "2025-05-08T22:31:36.650+0000",
                  "numberOfRooms": 1,
                  "numberOfGuests": 1,
                  "properties": [
                    {
                      "__typename": "Hotel",
                      "id": "NYCLX",
                      "basicInformation": {
                        "__typename": "HotelBasicInformation",
                        "name": "The Lexington Hotel, Autograph Collection",
                        "brand": {
                          "__typename": "Brand",
                          "id": "AK",
                          "code": null
                        },
                        "hasSpa": false,
                        "hasGolf": true,
                        "hasFitness": true,
                        "hasUniquePropertyLogo": false,
                        "newProperty": false,
                        "resort": false,
                        "latitude": 40.755013,
                        "longitude": -73.973252
                      },
                      "reviews": {
                        "__typename": "Reviews",
                        "numberOfReviews": {
                          "__typename": "ReviewContent",
                          "count": 3519,
                          "description": "Based on 3519 guest reviews"
                        },
                        "stars": {
                          "__typename": "starsContent",
                          "count": 3.9,
                          "description": "3.9 out of 5.0"
                        }
                      },
                      "media": {
                        "__typename": "HotelMediaContent",
                        "primaryImage": {
                          "__typename": "ProductImageConnection",
                          "edges": [
                            {
                              "__typename": "ProductImageConnectionEdge",
                              "node": {
                                "__typename": "ProductImage",
                                "imageUrls": {
                                  "__typename": "ImageRendition",
                                  "classicHorizontal": "/content/dam/marriott-renditions/NYCLX/nyclx-entrance-7634-hor-clsc.jpg"
                                },
                                "imageSrc": "/content/dam/marriott-digital/ak/us-canada/hws/n/nyclx/en_us/photo/unlimited/assets/nyclx-entrance-7634.jpg",
                                "title": "nyclx-entrance-7634",
                                "caption": "Exterior",
                                "isPrimary": true
                              }
                            }
                          ]
                        }
                      }
                    }
                  ]
                },
                {
                  "__typename": "CustomerWishlist",
                  "name": "BustedWishlist Updated",
                  "id": "7C51483C-DF5C-4C99-B755-07DE81BD1AB1",
                  "startDate": "2025-05-08T22:31:36.652+0000",
                  "endDate": "2025-05-08T22:31:36.652+0000",
                  "numberOfRooms": 1,
                  "numberOfGuests": 1,
                  "properties": [
                    {
                      "__typename": "Hotel",
                      "id": "MCOWC",
                      "basicInformation": {
                        "__typename": "HotelBasicInformation",
                        "name": "Orlando World Center Marriott",
                        "brand": {
                          "__typename": "Brand",
                          "id": "MC",
                          "code": null
                        },
                        "hasSpa": true,
                        "hasGolf": true,
                        "hasFitness": true,
                        "hasUniquePropertyLogo": false,
                        "newProperty": false,
                        "resort": true,
                        "latitude": 28.360086,
                        "longitude": -81.508582
                      },
                      "reviews": {
                        "__typename": "Reviews",
                        "numberOfReviews": {
                          "__typename": "ReviewContent",
                          "count": 7942,
                          "description": "Based on 7942 guest reviews"
                        },
                        "stars": {
                          "__typename": "starsContent",
                          "count": 4,
                          "description": "4.0 out of 5.0"
                        }
                      },
                      "media": {
                        "__typename": "HotelMediaContent",
                        "primaryImage": {
                          "__typename": "ProductImageConnection",
                          "edges": [
                            {
                              "__typename": "ProductImageConnectionEdge",
                              "node": {
                                "__typename": "ProductImage",
                                "imageUrls": {
                                  "__typename": "ImageRendition",
                                  "classicHorizontal": "/is/image/marriotts7prod/mc-mcowc-orlando-world-center19666-85260:Classic-Hor"
                                },
                                "imageSrc": "/content/dam/marriott-digital/mc/us-canada/hws/m/mcowc/en_us/photo/unlimited/assets/mc-mcowc-orlando-world-center19666-85260.jpg",
                                "title": "orlando-world-center19666",
                                "caption": "Resort Aerial",
                                "isPrimary": true
                              }
                            }
                          ]
                        }
                      }
                    },
                    {
                      "__typename": "Hotel",
                      "id": "MCOJW",
                      "basicInformation": {
                        "__typename": "HotelBasicInformation",
                        "name": "JW Marriott Orlando, Grande Lakes",
                        "brand": {
                          "__typename": "Brand",
                          "id": "JW",
                          "code": null
                        },
                        "hasSpa": true,
                        "hasGolf": true,
                        "hasFitness": true,
                        "hasUniquePropertyLogo": false,
                        "newProperty": false,
                        "resort": true,
                        "latitude": 28.401334,
                        "longitude": -81.428003
                      },
                      "reviews": {
                        "__typename": "Reviews",
                        "numberOfReviews": {
                          "__typename": "ReviewContent",
                          "count": 4376,
                          "description": "Based on 4376 guest reviews"
                        },
                        "stars": {
                          "__typename": "starsContent",
                          "count": 4.3,
                          "description": "4.3 out of 5.0"
                        }
                      },
                      "media": {
                        "__typename": "HotelMediaContent",
                        "primaryImage": {
                          "__typename": "ProductImageConnection",
                          "edges": [
                            {
                              "__typename": "ProductImageConnectionEdge",
                              "node": {
                                "__typename": "ProductImage",
                                "imageUrls": {
                                  "__typename": "ImageRendition",
                                  "classicHorizontal": "/is/image/marriotts7prod/jw-mcojw-jw-exterior-dusk-30849:Classic-Hor"
                                },
                                "imageSrc": "/content/dam/marriott-digital/jw/us-canada/hws/m/mcojw/en_us/photo/unlimited/assets/jw-mcojw-jw-exterior-dusk-30849.tif",
                                "title": "JW Exterior Dusk 30849",
                                "caption": "JW Exterior Dusk",
                                "isPrimary": true
                              }
                            }
                          ]
                        }
                      }
                    },
                    {
                      "__typename": "Hotel",
                      "id": "MCOGV",
                      "basicInformation": {
                        "__typename": "HotelBasicInformation",
                        "name": "Marriott's Grande Vista",
                        "brand": {
                          "__typename": "Brand",
                          "id": "MV",
                          "code": null
                        },
                        "hasSpa": true,
                        "hasGolf": true,
                        "hasFitness": true,
                        "hasUniquePropertyLogo": false,
                        "newProperty": false,
                        "resort": true,
                        "latitude": 28.397381,
                        "longitude": -81.454459
                      },
                      "reviews": {
                        "__typename": "Reviews",
                        "numberOfReviews": {
                          "__typename": "ReviewContent",
                          "count": null,
                          "description": null
                        },
                        "stars": {
                          "__typename": "starsContent",
                          "count": null,
                          "description": null
                        }
                      },
                      "media": {
                        "__typename": "HotelMediaContent",
                        "primaryImage": {
                          "__typename": "ProductImageConnection",
                          "edges": [
                            {
                              "__typename": "ProductImageConnectionEdge",
                              "node": {
                                "__typename": "ProductImage",
                                "imageUrls": {
                                  "__typename": "ImageRendition",
                                  "classicHorizontal": "/is/image/marriotts7prod/mv-mcogv-exterior-37577:Classic-Hor"
                                },
                                "imageSrc": "/content/dam/marriott-digital/mv/us-canada/hws/m/mcogv/en_us/photo/unlimited/assets/mv-mcogv-exterior-37577.jpg",
                                "title": "Exterior 37577",
                                "caption": "Exterior",
                                "isPrimary": true
                              }
                            }
                          ]
                        }
                      }
                    },
                    {
                      "__typename": "Hotel",
                      "id": "NYCLX",
                      "basicInformation": {
                        "__typename": "HotelBasicInformation",
                        "name": "The Lexington Hotel, Autograph Collection",
                        "brand": {
                          "__typename": "Brand",
                          "id": "AK",
                          "code": null
                        },
                        "hasSpa": false,
                        "hasGolf": true,
                        "hasFitness": true,
                        "hasUniquePropertyLogo": false,
                        "newProperty": false,
                        "resort": false,
                        "latitude": 40.755013,
                        "longitude": -73.973252
                      },
                      "reviews": {
                        "__typename": "Reviews",
                        "numberOfReviews": {
                          "__typename": "ReviewContent",
                          "count": 3519,
                          "description": "Based on 3519 guest reviews"
                        },
                        "stars": {
                          "__typename": "starsContent",
                          "count": 3.9,
                          "description": "3.9 out of 5.0"
                        }
                      },
                      "media": {
                        "__typename": "HotelMediaContent",
                        "primaryImage": {
                          "__typename": "ProductImageConnection",
                          "edges": [
                            {
                              "__typename": "ProductImageConnectionEdge",
                              "node": {
                                "__typename": "ProductImage",
                                "imageUrls": {
                                  "__typename": "ImageRendition",
                                  "classicHorizontal": "/content/dam/marriott-renditions/NYCLX/nyclx-entrance-7634-hor-clsc.jpg"
                                },
                                "imageSrc": "/content/dam/marriott-digital/ak/us-canada/hws/n/nyclx/en_us/photo/unlimited/assets/nyclx-entrance-7634.jpg",
                                "title": "nyclx-entrance-7634",
                                "caption": "Exterior",
                                "isPrimary": true
                              }
                            }
                          ]
                        }
                      }
                    }
                  ]
                }
              ]
            }
          }
        }        
        """
    }
}


struct MockWishlistEmpty: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery
    
    static var mockResultString: String {
        """
        {
          "data": {
            "customerWishlist": {
              "__typename": "WishlistResponse",
              "lastModifiedDate": "2023-10-12T15:50:42.604Z",
              "wishlists": []
            }
          }
        }
        """
    }
}

