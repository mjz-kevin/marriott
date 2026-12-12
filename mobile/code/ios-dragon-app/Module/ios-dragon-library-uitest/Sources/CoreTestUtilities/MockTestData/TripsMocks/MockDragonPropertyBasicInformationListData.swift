//
//  MockDragonPropertyBasicInformationListData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 10/18/25.
//

import Foundation

public struct MockDragonPropertyBasicInformationListData {
    
    public static func basicList() -> [String: Any] {
        return [
            "data": [
                "propertiesByIds": [
                    [
                        "__typename": "Hotel",
                        "id": "AQASE",
                        "basicInformation": [
                            "__typename": "HotelBasicInformation",
                            "bookable": true,
                            "category": 1,
                            "currency": "INR",
                            "gmtOffset": "-06:00",
                            "hasSpa": false,
                            "hasGolf": false,
                            "hasFitness": true,
                            "hasUniquePropertyLogo": false,
                            "latitude": -77.5247401,
                            "longitude": 166.9603134,
                            "legalName": "SE Growth Test Hotel",
                            "maxNumberInRooms": nil,
                            "numberOfRooms": 100,
                            "name": "SE Growth Test Hotel",
                            "newProperty": true,
                            "openingDate": "2025-07-01",
                            "participateRewards": true,
                            "resort": false,
                            "isMax": false,
                            "descriptions": [
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "The new state-of-the-art lobby at Marriott provides greater flexibility and choices for our guests. At the center of it all is The Bistro, your destination for a great breakfast, or drinks and dinner during the evening. You'll also enjoy inviting, flexible spaces where you can work or relax, free Wi-Fi throughout and easy access to the latest news, weather and airport conditions via our GoBoard technology. Plus, our well-equipped fitness center, indoor pool and whirlpool will help you stay refreshed and energized. Whether traveling for business or pleasure, your stay at Marriott is sure to be more comfortable.test",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "description",
                                        "description": "说明可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "Whether traveling for business or fun, Marriott® makes all of your travels successful by providing exactly what you need: spacious, thoughtful guest rooms; a hot breakfast buffet and services that help you be more productive and comfortable.",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "shortDescription",
                                        "description": "简短说明可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "Whether traveling for business or fun, Marriott® makes all of your travels successful by providing exactly what you need: spacious, thoughtful guest rooms; a hot breakfast buffet and services that help you be more productive and comfortable.",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "longDescription",
                                        "description": "长说明通常已翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "Located just 10 miles from the Capital of the USA",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "headerMessage",
                                        "description": "酒店网站欢迎辞或未用翻译语言描述"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": nil,
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "hotelMarketingCaption",
                                        "description": "酒店营销中重要的产品特色或未用翻译语言描述"
                                    ]
                                ]
                            ],
                            "brand": [
                                "__typename": "Brand",
                                "id": "SE",
                                "name": "Series by Marriott"
                            ]
                        ],
                        "contactInformation": [
                            "__typename": "PropertyContactInformation",
                            "address": [
                                "__typename": "PropertyAddress",
                                "city": "Ross Island",
                                "country": [
                                    "__typename": "Lookup",
                                    "code": "AQ",
                                    "description": "南极洲"
                                ],
                                "line1": "456 Resville Road",
                                "postalCode": "00000",
                                "stateProvince": nil
                            ],
                            "contactNumbers": [
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+12345671234"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "phone",
                                        "description": "电话"
                                    ]
                                ]
                            ]
                        ],
                        "reviews": [
                            "__typename": "Reviews",
                            "numberOfReviews": [
                                "__typename": "ReviewContent",
                                "count": nil,
                                "ratingSummary": nil
                            ]
                        ],
                        "acceptedPaymentMethods": [
                            "__typename": "PropertyAcceptedPaymentMethods",
                            "acceptedPaymentMethods": [
                                [
                                    "__typename": "PropertyAcceptedPaymentMethod",
                                    "asGuarantee": true,
                                    "asPayment": false,
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "2.PMT",
                                        "description": "直接账单担保"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyAcceptedPaymentMethod",
                                    "asGuarantee": false,
                                    "asPayment": true,
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "15.PMT",
                                        "description": "常客计划礼券或积分"
                                    ]
                                ]
                            ],
                            "creditcards": [
                                [
                                    "__typename": "Lookup",
                                    "code": "J",
                                    "description": "日本信用局（JCB）"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "D",
                                    "description": "大来信用证"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "M",
                                    "description": "万事达卡"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "UP",
                                    "description": "银联"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "V",
                                    "description": "Visa"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "A",
                                    "description": "美国运通"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "R",
                                    "description": "Discover"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "MR",
                                    "description": nil
                                ]
                            ]
                        ],
                        "matchingSearchFacets": [
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "free-internet"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "fitness-center"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "internet"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "pet-friendly"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "meeting-space"
                                ]
                            ]
                        ],
                        "media": [
                            "__typename": "HotelMediaContent",
                            "photoTour": []
                        ]
                    ],
                    [
                        "__typename": "Hotel",
                        "id": "NYCMQ",
                        "basicInformation": [
                            "__typename": "HotelBasicInformation",
                            "bookable": true,
                            "category": 7,
                            "currency": "USD",
                            "gmtOffset": "-05:00",
                            "hasSpa": true,
                            "hasGolf": true,
                            "hasFitness": true,
                            "hasUniquePropertyLogo": false,
                            "latitude": 40.758855,
                            "longitude": -73.985869,
                            "legalName": "New York Marriott® Marquis",
                            "maxNumberInRooms": 4,
                            "numberOfRooms": 1915,
                            "name": "纽约马奎斯万豪酒店",
                            "newProperty": false,
                            "openingDate": "1985-09-03",
                            "participateRewards": true,
                            "resort": false,
                            "isMax": false,
                            "descriptions": [
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "欢迎莅临下榻纽约万豪侯爵酒店，领略曼哈顿的神奇魅力，留下难忘回忆。我们的标志性酒店坐落在曼哈顿时代广场，四周环绕百老汇的璀璨华灯和众多世界有名景点。酒店餐厅经过重新设计，供应纽约风味菜品和创意佳肴。我们的宽敞客房配备众多现代设施，坐拥百老汇、时代广场和曼哈顿天际线景致，供您尽情放松休闲。我们的精致会议空间面积约 9,290 平米，配备众多先进的科技设施，是您举办活动的理想选择。无论您要策划一场假日派对、企业活动或特殊活动，我们都将协助您打造难忘体验。欢迎预订纽约万豪侯爵酒店客房，于时代广场中心地带畅享时尚、舒适、便利的住宿体验。",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "description",
                                        "description": "说明可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "New York Marriott Marquis is a contemporary New York, Times Square Hotel. Discover spacious accommodations and thoughtfully appointed amenities, including over 100,000 square feet of event space.",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "shortDescription",
                                        "description": "简短说明可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "New York Marriott Marquis is a contemporary New York, Times Square Hotel. Discover spacious accommodations and thoughtfully appointed amenities, including over 100,000 square feet of event space.",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "longDescription",
                                        "description": "长说明通常已翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "纽约万豪侯爵酒店地理位置优越，坐落在百老汇和西四十六大街。我们的时代广场酒店邻近多条地铁和火车线路，宾客举步可达剧院区、洛克菲勒中心等地。",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "location",
                                        "description": "位置说明可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "纽约万豪侯爵酒店地理位置优越，坐落在百老汇和西四十六大街。我们的时代广场酒店邻近多条地铁和火车线路，宾客举步可达剧院区、洛克菲勒中心等地。",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "salesMessage",
                                        "description": "销售信息可能未翻译"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "200 $ Destination fee per stay",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "destinationFeeDescription",
                                        "description": "酒店目的地费用（若有）明细说明"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "从我们位于时代广场花园的酒店欣赏大苹果",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "headerMessage",
                                        "description": "酒店网站欢迎辞或未用翻译语言描述"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "Recharge in our hotel rooms overlooking Times Square",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "room-header-caption",
                                        "description": "客房标题说明"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyDescription",
                                    "text": "无论您计划举办节日聚会、公司活动还是特殊场合，我们都会帮助您创造",
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "hotelMarketingCaption",
                                        "description": "酒店营销中重要的产品特色或未用翻译语言描述"
                                    ]
                                ]
                            ],
                            "brand": [
                                "__typename": "Brand",
                                "id": "MC",
                                "name": "万豪酒店"
                            ]
                        ],
                        "contactInformation": [
                            "__typename": "PropertyContactInformation",
                            "address": [
                                "__typename": "PropertyAddress",
                                "city": "新杰西",
                                "country": [
                                    "__typename": "Lookup",
                                    "code": "US",
                                    "description": "美国"
                                ],
                                "line1": "测试1、测试2",
                                "postalCode": "10036",
                                "stateProvince": [
                                    "__typename": "Lookup",
                                    "code": "NY",
                                    "description": "纽约州"
                                ]
                            ],
                            "contactNumbers": [
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+18008434898"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "reservation",
                                        "description": "预订"
                                    ]
                                ],
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+12127048930"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "fax",
                                        "description": "传真"
                                    ]
                                ],
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+12123981900"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "phone",
                                        "description": "电话"
                                    ]
                                ],
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+12127048969"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "sales fax",
                                        "description": "销售传真"
                                    ]
                                ],
                                [
                                    "__typename": "ContactNumber",
                                    "phoneNumber": [
                                        "__typename": "PhoneNumber",
                                        "original": "+12123981900"
                                    ],
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "sales",
                                        "description": "销售电话"
                                    ]
                                ]
                            ]
                        ],
                        "reviews": [
                            "__typename": "Reviews",
                            "numberOfReviews": [
                                "__typename": "ReviewContent",
                                "count": 11669,
                                "ratingSummary": []
                            ]
                        ],
                        "acceptedPaymentMethods": [
                            "__typename": "PropertyAcceptedPaymentMethods",
                            "acceptedPaymentMethods": [
                                [
                                    "__typename": "PropertyAcceptedPaymentMethod",
                                    "asGuarantee": true,
                                    "asPayment": false,
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "2.PMT",
                                        "description": "直接账单担保"
                                    ]
                                ],
                                [
                                    "__typename": "PropertyAcceptedPaymentMethod",
                                    "asGuarantee": false,
                                    "asPayment": true,
                                    "type": [
                                        "__typename": "Lookup",
                                        "code": "15.PMT",
                                        "description": "常客计划礼券或积分"
                                    ]
                                ]
                            ],
                            "creditcards": [
                                [
                                    "__typename": "Lookup",
                                    "code": "R",
                                    "description": "Discover"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "M",
                                    "description": "万事达卡"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "D",
                                    "description": "大来信用证"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "V",
                                    "description": "Visa"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "UP",
                                    "description": "银联"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "J",
                                    "description": "日本信用局（JCB）"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "A",
                                    "description": "美国运通"
                                ],
                                [
                                    "__typename": "Lookup",
                                    "code": "MR",
                                    "description": nil
                                ]
                            ]
                        ],
                        "matchingSearchFacets": [
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "restaurant-on-site"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "pool"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "fitness-center"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "business-center"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "internet"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "room-service"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "parking"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "spa"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "beach"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "marriott-certified-wedding-planner"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "certified-meeting-planner"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "meeting-space"
                                ]
                            ],
                            [
                                "__typename": "PropertySearchFacetMatch",
                                "dimension": [
                                    "__typename": "LocalizedLookup",
                                    "code": "meeting-services-app"
                                ]
                            ]
                        ],
                        "media": [
                            "__typename": "HotelMediaContent",
                            "photoTour": [
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmarriott-marquis-16216-29195:Classic-Ver"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmarriott-marquis-16216-29195:Feature-Ver"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmarriott-marquis-16216-29195:Pano-Ver"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmarriott-marquis-16216-29195:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmarriott-marquis-16216-29195:Wide-Ver"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "mc-nycmq-nycmarriott-marquis-16216-29195"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0167:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0167:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0167:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0167:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0167:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-exterior-0167"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "时代广场酒店主外观",
                                                "marketingCaption": nil,
                                                "title": "主外观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 2,
                                            "name": "nycmq-exterior-0166"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-times-square-photo-42496:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-times-square-photo-42496:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-times-square-photo-42496:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-times-square-photo-42496:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-times-square-photo-42496:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 3,
                                            "name": "mc-nycmq-times-square-photo-42496"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "情侣，对饮，香槟",
                                                "marketingCaption": "Couple toasting to Times Square",
                                                "title": "欣赏时代广场的情侣"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-33247:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-33247:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-33247:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-33247:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-33247:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 4,
                                            "name": "mc-nycmq-lifestyle-33247"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-41570:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-41570:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-41570:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-41570:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-41570:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 5,
                                            "name": "mc-nycmq-lifestyle-41570"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-view-14799-46157:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-view-14799-46157:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-view-14799-46157:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-view-14799-46157:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-view-14799-46157:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 6,
                                            "name": "mc-nycmq-family-view-14799-46157"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-cochere-0168-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-cochere-0168-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-cochere-0168-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-cochere-0168-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-cochere-0168-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 7,
                                            "name": "nycmq-cochere-0168"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15566:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15566:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15566:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15566:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15566:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 8,
                                            "name": "mc-nycmq-lifestyle-15566"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "接待",
                                                "marketingCaption": nil,
                                                "title": "宾客接待区"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-reception-29265:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-reception-29265:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-reception-29265:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-reception-29265:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-reception-29265:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 9,
                                            "name": "nycmq-reception-29265"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "电梯",
                                                "marketingCaption": nil,
                                                "title": "客房电梯"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2173-39714:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2173-39714:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2173-39714:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2173-39714:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2173-39714:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 10,
                                            "name": "nycmq-guestroom-elevators-39714"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "hotel-view",
                                        "description": "酒店景观"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-suite-6003-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 0,
                                            "name": "nycmq-double-suite-6003"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-deluxe-king-6005-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 1,
                                            "name": "nycmq-deluxe-king-6005"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-king-suite-6004-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 2,
                                            "name": "nycmq-king-suite-6004"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6012-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 3,
                                            "name": "nycmq-premier-suite-6012"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-premier-suite-6011-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 4,
                                            "name": "nycmq-premier-suite-6011"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": "总统套房 - 起居区"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-presidential-suite-6026-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-presidential-suite-6026-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-presidential-suite-6026-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-presidential-suite-6026-hor-wide.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-presidential-suite-6026-sq.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "PRES"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 5,
                                            "name": "nycmq-presidential-suite-6026"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-presidential-suite-3585-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-presidential-suite-3585-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-presidential-suite-3585-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-presidential-suite-3585-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-presidential-suite-3585-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "PRES"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 6,
                                            "name": "nycmq-presidential-suite-3585"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-bathroom-6027-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-bathroom-6027-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-bathroom-6027-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-bathroom-6027-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-bathroom-6027-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "PRES"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 7,
                                            "name": "nycmq-bathroom-6027"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "suites",
                                        "description": "套房"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": "尊贵特大床房"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-premier-guestroom-6021-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-premier-guestroom-6021-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-premier-guestroom-6021-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-premier-guestroom-6021-hor-wide.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-premier-guestroom-6021-sq.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DLCN"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 0,
                                            "name": "nycmq-premier-guestroom-6021"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-king-ball-drop-view-13841-14482:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 1,
                                            "name": "mc-nycmq-king-ball-drop-view-13841-14482"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-6031:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-6031:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-6031:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-6031:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-6031:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 2,
                                            "name": "nycmq-king-guestroom-6031"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6008:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 3,
                                            "name": "nycmq-double-guestroom-6008"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 4,
                                            "name": "nycmq-king-guestroom-3586"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6009:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6009:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6009:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6009:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6009:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 5,
                                            "name": "nycmq-connecting-guestroom-6009"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-dd-ball-drop-view-r-20051-35423:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 6,
                                            "name": "mc-nycmq-dd-ball-drop-view-r-20051-35423"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-dd-room-14673:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 7,
                                            "name": "mc-nycmq-standard-dd-room-14673"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-king-ts-no-24065-12295:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 8,
                                            "name": "mc-nycmq-standard-king-ts-no-24065-12295"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-accessible-11938-84989:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-accessible-11938-84989:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-accessible-11938-84989:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-accessible-11938-84989:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-standard-accessible-11938-84989:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 9,
                                            "name": "mc-nycmq-standard-accessible-11938-84989"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-double-guestroom-6030:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 10,
                                            "name": "nycmq-double-guestroom-6030"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-connecting-guestroom-6002:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 11,
                                            "name": "nycmq-connecting-guestroom-6002"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-guestroom-entertainment-6007:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DLCN"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 12,
                                            "name": "nycmq-guestroom-entertainment-6007"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6000:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6000:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6000:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6000:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6000:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DLCN"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 13,
                                            "name": "nycmq-bathroom-6000"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6025:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6025:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6025:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6025:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-bathroom-6025:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DLCN"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 14,
                                            "name": "nycmq-bathroom-6025"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-accessible-bathroom-5999-ver-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 15,
                                            "name": "nycmq-accessible-bathroom-5999"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "guest-rooms",
                                        "description": "客房"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmq-m-club-67145-15320:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmq-m-club-67145-15320:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmq-m-club-67145-15320:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmq-m-club-67145-15320:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-nycmq-m-club-67145-15320:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-m-club-67145"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "联邦快递中心",
                                                "marketingCaption": "Our Onsite FedEx Business center is located on the seventh floor.",
                                                "title": "联邦快递中心"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-fedex-center-6068:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-fedex-center-6068:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-fedex-center-6068:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-fedex-center-6068:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-fedex-center-6068:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-fedex-center-6068"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "行政酒廊",
                                                "marketingCaption": nil,
                                                "title": "万豪贵宾廊景观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-view-92981:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 2,
                                            "name": "nycmq-club-view-92981"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-bar-54781-13849:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-bar-54781-13849:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-bar-54781-13849:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-bar-54781-13849:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-m-club-bar-54781-13849:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 3,
                                            "name": "nycmq-m-club-13849"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "男士、万豪贵宾廊、入口",
                                                "marketingCaption": "Man walking into M Club to enjoy his stay",
                                                "title": "走进万豪贵宾廊的男士"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-16830:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-16830:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-16830:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-16830:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-16830:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 4,
                                            "name": "mc-nycmq-lifestyle-16830"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "女士、手机、万豪贵宾廊",
                                                "marketingCaption": "Woman reading her phone in the M Club",
                                                "title": "万豪贵宾廊的女士"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15025:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15025:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15025:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15025:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-15025:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 5,
                                            "name": "mc-nycmq-lifestyle-15025"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "services",
                                        "description": "服务"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "时代广场酒店主外观",
                                                "marketingCaption": nil,
                                                "title": "主外观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-exterior-0166:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-exterior-0166"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "休闲区",
                                                "marketingCaption": nil,
                                                "title": "百老汇酒廊 - 景观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-broadway-lounge-67908"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-guestroom-3586:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 2,
                                            "name": "nycmq-king-guestroom-3586"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "preferred",
                                        "description": nil
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-travel-traders-gift-shop-23413:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-travel-traders-gift-shop-23413:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-travel-traders-gift-shop-23413:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-travel-traders-gift-shop-23413:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-travel-traders-gift-shop-23413:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-gift-shop-23413"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-11944:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-11944:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-11944:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-11944:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-11944:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "mc-nycmq-lifestyle-11944"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "features",
                                        "description": "特色"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "休闲区",
                                                "marketingCaption": nil,
                                                "title": "百老汇酒廊 - 景观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-67908:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-broadway-lounge-67908"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Travel Trader's 礼品店咖啡厅",
                                                "marketingCaption": "Our Gift Shop Cafe, located on lobby level, is a one stop shop. Come in and look for the perfect souvenir to bring home, or need a quick bite, the cafe offers food on-the-go as well as hot and cold beverages.",
                                                "title": "Travel Trader's 礼品店咖啡厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-gift-shop-6083:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-gift-shop-6083:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-gift-shop-6083:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-gift-shop-6083:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-gift-shop-6083:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-gift-shop-6083"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Broadway 酒廊 - Perch 露台南区",
                                                "marketingCaption": "On the South end of Broadway lounge and located eight stories above Times Square, Perch Terrace South may be the best view of the famous New Year's Eve Ball Drop.",
                                                "title": "Broadway 酒廊 - Perch 露台南区"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6076:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6076:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6076:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6076:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6076:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 2,
                                            "name": "nycmq-broadway-lounge-6076"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Broadway 酒廊",
                                                "marketingCaption": "Take in the panoramic view of Times Square while enjoying dinner and drinks at the Broadway Lounge.",
                                                "title": "百老汇酒廊餐饮"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-2360:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-2360:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-2360:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-2360:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-2360:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 3,
                                            "name": "nycmq-broadway-lounge-2360"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "自助早餐",
                                                "marketingCaption": "The hotel's expansive breakfast buffet serves delicious hot and cold items.",
                                                "title": "自助早餐"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-breakfast-buffet-6067:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-breakfast-buffet-6067:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-breakfast-buffet-6067:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-breakfast-buffet-6067:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-breakfast-buffet-6067:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 4,
                                            "name": "nycmq-breakfast-buffet-6067"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Broadway 酒廊 - Perch 露台北区",
                                                "marketingCaption": "An extension of Broadway Lounge, Perch Terrace North sits on top of Times Square where you can soak in the sites and sound of New York City.",
                                                "title": "Broadway 酒廊 - Perch 露台北区"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6077:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6077:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6077:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6077:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-broadway-lounge-6077:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 5,
                                            "name": "nycmq-broadway-lounge-6077"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "百老汇酒廊开放式比萨厨房景观",
                                                "marketingCaption": nil,
                                                "title": "百老汇酒廊 - 开放式比萨厨房"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-pizza-47040:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-pizza-47040:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-pizza-47040:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-pizza-47040:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-pizza-47040:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 6,
                                            "name": "nycmq-broadway-lounge-47040"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": "百老汇酒廊 - 景观"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-broadway-lounge-6090-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-broadway-lounge-6090-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-broadway-lounge-6090-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-broadway-lounge-6090-hor-wide.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/marriottassets/marriott/NYCMQ/nycmq-broadway-lounge-6090-sq.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 7,
                                            "name": "nycmq-broadway-lounge-6090"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Revel & Rye 酒吧和餐厅",
                                                "marketingCaption": "The Redesigned restaurant is a modern and sophisticated space that is serving a menu which celebrates the flavors of New York City.",
                                                "title": "Revel & Rye 酒吧和餐厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-revel-rye-2363:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-revel-rye-2363:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-revel-rye-2363:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-revel-rye-2363:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-revel-rye-2363:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 8,
                                            "name": "nycmq-revel-rye-2363"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-bound-packa29030-32006:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-bound-packa29030-32006:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-bound-packa29030-32006:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-bound-packa29030-32006:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-bound-packa29030-32006:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 9,
                                            "name": "mc-nycmq-broadway-bound-packa29030-32006"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-7-26664:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-7-26664:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-7-26664:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-7-26664:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-7-26664:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 10,
                                            "name": "mc-nycmq-family-broadway-lounge-7-26664"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-4-37546:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-4-37546:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-4-37546:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-4-37546:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-broadway-lounge-4-37546:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 11,
                                            "name": "mc-nycmq-family-broadway-lounge-4-37546"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-15706-72472:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-15706-72472:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-15706-72472:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-15706-72472:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-15706-72472:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 12,
                                            "name": "mc-nycmq-revel-and-rye-15706-72472"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pizza-oven-20327:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pizza-oven-20327:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pizza-oven-20327:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pizza-oven-20327:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pizza-oven-20327:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 13,
                                            "name": "mc-nycmq-pizza-oven-20327"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-lunch-20138-39819:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-lunch-20138-39819:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-lunch-20138-39819:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-lunch-20138-39819:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-revel-and-rye-lunch-20138-39819:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 14,
                                            "name": "mc-nycmq-revel-and-rye-lunch-20138-39819"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-39812-54567:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-39812-54567:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-39812-54567:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-39812-54567:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-lounge-39812-54567:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 15,
                                            "name": "mc-nycmq-broadway-lounge-39812-54567"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-food-at-hotel-resta14577-49486:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-food-at-hotel-resta14577-49486:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-food-at-hotel-resta14577-49486:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-food-at-hotel-resta14577-49486:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-food-at-hotel-resta14577-49486:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 16,
                                            "name": "mc-nycmq-food-at-hotel-resta14577-49486"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cocktails-on-perch-35449:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cocktails-on-perch-35449:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cocktails-on-perch-35449:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cocktails-on-perch-35449:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cocktails-on-perch-35449:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 17,
                                            "name": "mc-nycmq-cocktails-on-perch-35449"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-raw-bar-nye-30949:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-raw-bar-nye-30949:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-raw-bar-nye-30949:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-raw-bar-nye-30949:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-raw-bar-nye-30949:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 18,
                                            "name": "mc-nycmq-raw-bar-nye-30949"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cannoli-nye-23912:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cannoli-nye-23912:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cannoli-nye-23912:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cannoli-nye-23912:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cannoli-nye-23912:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 19,
                                            "name": "mc-nycmq-cannoli-nye-23912"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-wide-shot-of-table-31841:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-wide-shot-of-table-31841:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-wide-shot-of-table-31841:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-wide-shot-of-table-31841:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-wide-shot-of-table-31841:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 20,
                                            "name": "mc-nycmq-wide-shot-of-table-31841"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ribeye-39377:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ribeye-39377:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ribeye-39377:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ribeye-39377:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ribeye-39377:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 21,
                                            "name": "mc-nycmq-ribeye-39377"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mushrooms-40045:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mushrooms-40045:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mushrooms-40045:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mushrooms-40045:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mushrooms-40045:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 22,
                                            "name": "mc-nycmq-mushrooms-40045"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-tuna-tartar-32156:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-tuna-tartar-32156:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-tuna-tartar-32156:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-tuna-tartar-32156:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-tuna-tartar-32156:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 23,
                                            "name": "mc-nycmq-tuna-tartar-32156"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fries-39763:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fries-39763:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fries-39763:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fries-39763:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fries-39763:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 24,
                                            "name": "mc-nycmq-fries-39763"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duck-29564:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duck-29564:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duck-29564:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duck-29564:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duck-29564:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 25,
                                            "name": "mc-nycmq-duck-29564"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-salad-and-parmesan-20319:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-salad-and-parmesan-20319:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-salad-and-parmesan-20319:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-salad-and-parmesan-20319:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-salad-and-parmesan-20319:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 26,
                                            "name": "mc-nycmq-salad-and-parmesan-20319"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pigs-n-blanket-14119:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pigs-n-blanket-14119:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pigs-n-blanket-14119:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pigs-n-blanket-14119:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pigs-n-blanket-14119:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 27,
                                            "name": "mc-nycmq-pigs-n-blanket-14119"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ice-cream-15360:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ice-cream-15360:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ice-cream-15360:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ice-cream-15360:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ice-cream-15360:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 28,
                                            "name": "mc-nycmq-ice-cream-15360"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cake-13823:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cake-13823:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cake-13823:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cake-13823:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-cake-13823:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 29,
                                            "name": "mc-nycmq-cake-13823"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-burger-fries-martini-25948:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-burger-fries-martini-25948:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-burger-fries-martini-25948:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-burger-fries-martini-25948:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-burger-fries-martini-25948:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 30,
                                            "name": "mc-nycmq-burger-fries-martini-25948"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pastrami-martini-20374:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pastrami-martini-20374:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pastrami-martini-20374:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pastrami-martini-20374:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-pastrami-martini-20374:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 31,
                                            "name": "mc-nycmq-pastrami-martini-20374"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-martini-18106:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-martini-18106:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-martini-18106:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-martini-18106:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-martini-18106:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 32,
                                            "name": "mc-nycmq-martini-18106"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "dining",
                                        "description": "餐饮"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0014-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0014-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0014-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0014-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0014-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-fitness-0014"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0071-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0071-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0071-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0071-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-fitness-0071-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-fitness-0071"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "recreation-and-fitness",
                                        "description": "娱乐和健身"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-36622-91365:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-36622-91365:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-36622-91365:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-36622-91365:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-36622-91365:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "mc-nycmq-kids-drawing-36622-91365"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-32568-17395:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-32568-17395:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-32568-17395:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-32568-17395:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-kids-drawing-32568-17395:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "mc-nycmq-kids-drawing-32568-17395"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "activities",
                                        "description": "活动"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-park-0111-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-park-0111-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-park-0111-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-park-0111-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-park-0111-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-attraction-park-0111"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-rock-0112-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-rock-0112-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-rock-0112-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-rock-0112-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-rock-0112-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-attraction-rock-0112"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-theater-0146-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-theater-0146-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-theater-0146-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-theater-0146-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-theater-0146-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 2,
                                            "name": "nycmq-attraction-theater-0146"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-broadway-0147-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-broadway-0147-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-broadway-0147-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-broadway-0147-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-broadway-0147-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 3,
                                            "name": "nycmq-attraction-broadway-0147"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-city-0151-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-city-0151-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-city-0151-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-city-0151-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-attraction-city-0151-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 4,
                                            "name": "nycmq-attraction-city-0151"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "房卡、时代广场",
                                                "marketingCaption": "Guest excited to be in Times Square with hotel key card",
                                                "title": "手持房卡的宾客"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-39778:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-39778:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-39778:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-39778:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-lifestyle-39778:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 5,
                                            "name": "mc-nycmq-lifestyle-39778"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "nearby-attractions",
                                        "description": "附近风景名胜"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Majestic 综合厅 - 剧院式布置",
                                                "marketingCaption": "Majestic Complex is a newly renovated meeting room that can hold up to 335 in a theater style set up.",
                                                "title": "Majestic 综合厅 - 剧院式布置"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-majestic-complex-6065:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-majestic-complex-6065:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-majestic-complex-6065:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-majestic-complex-6065:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-majestic-complex-6065:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 0,
                                            "name": "nycmq-majestic-complex-6065"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Majestic 综合厅 - 酒会布置",
                                                "marketingCaption": "Schubert Complex is a newly renovated space perfect for receptions or banquets with a capacity to hold up to 350 people.",
                                                "title": "Majestic 综合厅 - 酒会布置"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-shubert-complex-6075:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-shubert-complex-6075:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-shubert-complex-6075:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-shubert-complex-6075:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-shubert-complex-6075:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 1,
                                            "name": "nycmq-shubert-complex-6075"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Barrymore",
                                                "marketingCaption": "The Barrymore is a redesigned space that is perfect for small breakouts and meetings for up to 80 people.",
                                                "title": "Barrymore"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-barrymore-6073:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-barrymore-6073:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-barrymore-6073:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-barrymore-6073:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-barrymore-6073:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 2,
                                            "name": "nycmq-barrymore-6073"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Majestic 综合厅 - 课桌式布置",
                                                "marketingCaption": "The hotel's meeting space can be arranged to host large training sessions, seminars, and breakout rooms.",
                                                "title": "Majestic 综合厅 - 课桌式布置"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-juilliard-complex-6089:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-juilliard-complex-6089:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-juilliard-complex-6089:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-juilliard-complex-6089:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-juilliard-complex-6089:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 3,
                                            "name": "nycmq-juilliard-complex-6089"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "宴会厅",
                                                "marketingCaption": nil,
                                                "title": "Westside 宴会厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-55075:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-55075:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-55075:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-55075:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-55075:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 4,
                                            "name": "nycmq-westside-ballroom-55075"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Marquis 宴会厅",
                                                "marketingCaption": "The Marquis Ballroom opens up onto the Ninth Floor Terrace which sits in the center of the hotel's iconic atrium.",
                                                "title": "Marquis 宴会厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-marquis-ballroom-6074:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-marquis-ballroom-6074:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-marquis-ballroom-6074:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-marquis-ballroom-6074:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-marquis-ballroom-6074:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 5,
                                            "name": "nycmq-marquis-ballroom-6074"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "Juilliard 综合厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-juilliard-complex-89407:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-juilliard-complex-89407:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-juilliard-complex-89407:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-juilliard-complex-89407:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-juilliard-complex-89407:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 6,
                                            "name": "nycmq-juilliard-complex-89407"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "Westside 宴会厅：未来会议",
                                                "marketingCaption": nil,
                                                "title": "Westside 宴会厅：未来会议"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-ballroom-0132:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-ballroom-0132:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-ballroom-0132:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-ballroom-0132:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-ballroom-0132:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 7,
                                            "name": "nycmq-ballroom-0132"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0107-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0107-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0107-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0107-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0107-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 8,
                                            "name": "nycmq-ballroom-0107"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-newyear-0152-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-newyear-0152-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-newyear-0152-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-newyear-0152-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-newyear-0152-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 9,
                                            "name": "nycmq-newyear-0152"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0133-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0133-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0133-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0133-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0133-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 10,
                                            "name": "nycmq-ballroom-0133"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-34411:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-34411:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-34411:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-34411:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-34411:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 11,
                                            "name": "mc-nycmq-urban-cabana-34411"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "凉亭会议布置",
                                                "marketingCaption": "Urban Cabana setup for meeting",
                                                "title": "都市凉亭会议布置"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-27026:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-27026:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-27026:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-27026:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-27026:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 12,
                                            "name": "mc-nycmq-urban-cabana-27026"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-14074:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-14074:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-14074:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-14074:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-urban-cabana-14074:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 13,
                                            "name": "mc-nycmq-urban-cabana-14074"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0035-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0035-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0035-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0035-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-ballroom-0035-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 14,
                                            "name": "nycmq-ballroom-0035"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "怀尔德"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2318-17985:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2318-17985:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2318-17985:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2318-17985:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2318-17985:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 15,
                                            "name": "nycmq-wilder-17985"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "Ziegfeld"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2274-26767:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2274-26767:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2274-26767:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2274-26767:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2274-26767:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 16,
                                            "name": "nycmq-ziegfeld-26767"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "Lyceum 综合厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2119-14300:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2119-14300:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2119-14300:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2119-14300:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2119-14300:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 17,
                                            "name": "nycmq-lyceum-complex-14300"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "O'Neil"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2301-27568:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2301-27568:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2301-27568:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2301-27568:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_2301-27568:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 18,
                                            "name": "nycmq-conference-room-27568"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "Gilbert 会议室"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-gilbert-conference-room-79210:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-gilbert-conference-room-79210:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-gilbert-conference-room-79210:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-gilbert-conference-room-79210:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-gilbert-conference-room-79210:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 19,
                                            "name": "nycmq-gilbert-conference-79210"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "前厅",
                                                "marketingCaption": nil,
                                                "title": "六楼前厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-sixth-floor-foyer-68841:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-sixth-floor-foyer-68841:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-sixth-floor-foyer-68841:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-sixth-floor-foyer-68841:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-sixth-floor-foyer-68841:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 20,
                                            "name": "nycmq-sixth-floor-68841"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "宴会厅",
                                                "marketingCaption": nil,
                                                "title": "Odets"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-odets-banquet-space-17154:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-odets-banquet-space-17154:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-odets-banquet-space-17154:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-odets-banquet-space-17154:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-odets-banquet-space-17154:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 21,
                                            "name": "nycmq-banquet-space-17154"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "Duffy & Columbia"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duffy-and-columbia-25177:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duffy-and-columbia-25177:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duffy-and-columbia-25177:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duffy-and-columbia-25177:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-duffy-and-columbia-25177:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 22,
                                            "name": "nycmq-duffy-columbia-25177"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "前厅",
                                                "marketingCaption": nil,
                                                "title": "五楼前厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fifth-floor-foyer-66833:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fifth-floor-foyer-66833:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fifth-floor-foyer-66833:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fifth-floor-foyer-66833:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-fifth-floor-foyer-66833:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 23,
                                            "name": "nycmq-fifth-floor-66833"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "艾斯特宴会厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5742-19821:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5742-19821:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5742-19821:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5742-19821:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5742-19821:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 24,
                                            "name": "nycmq-astor-ballroom-19821"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "布雷赫特"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-2270-18414:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-2270-18414:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-2270-18414:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-2270-18414:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-2270-18414:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 25,
                                            "name": "nycmq-brecht-18414"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "综合会议室",
                                                "marketingCaption": nil,
                                                "title": "Empire 综合厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-empire-complex-35643:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-empire-complex-35643:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-empire-complex-35643:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-empire-complex-35643:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-empire-complex-35643:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 26,
                                            "name": "nycmq-empire-complex-35643"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "会议室",
                                                "marketingCaption": nil,
                                                "title": "迎宾区和艾斯特宴会厅"
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5716-27345:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5716-27345:Wide-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5716-27345:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5716-27345:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-mg_5716-27345:Classic-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 27,
                                            "name": "nycmq-astor-ballroom-27345"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27206:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27206:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27206:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27206:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27206:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 28,
                                            "name": "mc-nycmq-broadway-ballroom-27206"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-11537:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-11537:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-11537:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-11537:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-11537:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 29,
                                            "name": "mc-nycmq-westside-ballroom-11537"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27221:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27221:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27221:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27221:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-broadway-ballroom-27221:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 30,
                                            "name": "mc-nycmq-broadway-ballroom-27221"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ballroom-nye-32763:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ballroom-nye-32763:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ballroom-nye-32763:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ballroom-nye-32763:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-ballroom-nye-32763:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 31,
                                            "name": "mc-nycmq-ballroom-nye-32763"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-34384:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-34384:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-34384:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-34384:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-westside-ballroom-34384:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [],
                                            "index": 32,
                                            "name": "mc-nycmq-westside-ballroom-34384"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "events-and-meetings",
                                        "description": "活动与会议"
                                    ]
                                ],
                                [
                                    "__typename": "HotelPhotoTour",
                                    "images": [
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-clsc.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-feat.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-pano.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-sq.jpg"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/NYCMQ/nycmq-double-bedded-floor-plan-9365-hor-wide.jpg"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DCTY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DBDB"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 0,
                                            "name": "nycmq-double-bedded-floor-plan-9365"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-doubled-floor-plan-9369:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-doubled-floor-plan-9369:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-doubled-floor-plan-9369:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-doubled-floor-plan-9369:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-doubled-floor-plan-9369:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZB"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 1,
                                            "name": "nycmq-king-doubled-floor-plan-9369"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9370:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DLCN"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 2,
                                            "name": "nycmq-king-room-floor-plan-9370"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9371:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9371:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9371:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9371:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9371:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZA"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 3,
                                            "name": "nycmq-king-room-floor-plan-9371"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9372:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9372:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9372:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9372:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-room-floor-plan-9372:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "CITY"
                                                        ],
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "GENR"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 4,
                                            "name": "nycmq-king-room-floor-plan-9372"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9363:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9363:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9363:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9363:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9363:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "DSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 5,
                                            "name": "nycmq-king-suite-floor-plan-9363"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9364:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9364:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9364:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9364:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9364:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "KSTE"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 6,
                                            "name": "nycmq-king-suite-floor-plan-9364"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9366:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9366:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9366:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9366:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/nycmq-king-suite-floor-plan-9366:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "EXEC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 7,
                                            "name": "nycmq-king-suite-floor-plan-9366"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": nil,
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-deluxe-k-suite-2-dd-17068:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-deluxe-k-suite-2-dd-17068:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-deluxe-k-suite-2-dd-17068:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-deluxe-k-suite-2-dd-17068:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-deluxe-k-suite-2-dd-17068:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZD"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 8,
                                            "name": "mc-nycmq-deluxe-k-suite-2-dd-17068"
                                        ],
                                        [
                                            "__typename": "HotelPhotoTourImage",
                                            "captions": [
                                                "__typename": "HotelPhotoTourCaptions",
                                                "alternateText": "家庭套房及双人双床",
                                                "marketingCaption": nil,
                                                "title": nil
                                            ],
                                            "metadata": [
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "classic",
                                                        "description": "经典"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-suite-floor-plan-36231:Classic-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "feature",
                                                        "description": "特色"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-suite-floor-plan-36231:Feature-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "pano",
                                                        "description": "全景"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-suite-floor-plan-36231:Pano-Hor"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "square",
                                                        "description": "方形"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-suite-floor-plan-36231:Square"
                                                ],
                                                [
                                                    "__typename": "HotelPhotoTourImageMetadata",
                                                    "aspectRatio": [
                                                        "__typename": "Lookup",
                                                        "code": "wide",
                                                        "description": "宽"
                                                    ],
                                                    "imageFile": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/mc-nycmq-family-suite-floor-plan-36231:Wide-Hor"
                                                ]
                                            ],
                                            "roomTags": [
                                                [
                                                    "__typename": "HotelPhotoTourRoomTag",
                                                    "roomAttributes": nil,
                                                    "roomPools": [
                                                        [
                                                            "__typename": "HotelRoomPool",
                                                            "id": "ZZZC"
                                                        ]
                                                    ],
                                                    "roomTypes": nil
                                                ]
                                            ],
                                            "index": 9,
                                            "name": "mc-nycmq-family-suite-floor-plan-36231"
                                        ]
                                    ],
                                    "photoCategory": [
                                        "__typename": "Lookup",
                                        "code": "guest-room-floor-plan",
                                        "description": "客房楼层平面图"
                                    ]
                                ]
                            ]
                        ]
                    ]
                ],
                "contactlessFeatures": nil
            ],
        ]
    }
}
